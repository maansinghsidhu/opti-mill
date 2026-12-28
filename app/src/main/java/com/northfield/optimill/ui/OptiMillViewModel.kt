package com.northfield.optimill.ui

import android.app.Activity
import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.northfield.optimill.R
import com.northfield.optimill.data.billing.AppTier
import com.northfield.optimill.data.billing.BillingState
import com.northfield.optimill.data.billing.PlayBillingRepository
import com.northfield.optimill.data.billing.ProPlanType
import com.northfield.optimill.data.export.OpticalPdfExporter
import com.northfield.optimill.data.local.MeasurementHistoryEntity
import com.northfield.optimill.data.local.OpticalDatabase
import com.northfield.optimill.data.local.OpticalProfileEntity
import com.northfield.optimill.data.local.ThemeMode
import com.northfield.optimill.data.local.UserPreferences
import com.northfield.optimill.data.local.UserPreferencesRepository
import com.northfield.optimill.data.remote.CloudAccountInfo
import com.northfield.optimill.data.remote.CloudVaultRepository
import com.northfield.optimill.data.remote.GeminiRxScannerRepository
import com.northfield.optimill.domain.ActiveEyeTarget
import com.northfield.optimill.domain.CalibrationReference
import com.northfield.optimill.domain.CalibrationState
import com.northfield.optimill.domain.FrameBoxSpec
import com.northfield.optimill.domain.OpticalExportFormatter
import com.northfield.optimill.domain.OpticalGeometryEngine
import com.northfield.optimill.domain.OpticalMeasurementResult
import com.northfield.optimill.domain.OpticalProfileBackup
import com.northfield.optimill.domain.PrescriptionRecord
import com.northfield.optimill.domain.PupilCoordinates
import com.northfield.optimill.domain.WorkbenchStep
import com.northfield.optimill.widget.OptiMillPdWidget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.math.max

enum class ActiveModalSheet {
    NONE,
    PRO,
    SETTINGS,
    RX_SCAN,
    NEW_PROFILE,
}

sealed interface SettingsIntent {
    data class DynamicColor(val enabled: Boolean) : SettingsIntent
    data class Theme(val mode: ThemeMode) : SettingsIntent
    data class ReadingDistance(val distanceMm: Int) : SettingsIntent
    data class DebugProPreview(val enabled: Boolean) : SettingsIntent
}

sealed interface CloudIntent {
    data class SignIn(val activity: Activity) : CloudIntent
    data object SyncNow : CloudIntent
    data object SignOut : CloudIntent
}

data class OptiMillUiState(
    val currentStep: WorkbenchStep = WorkbenchStep.CALIBRATE,
    val calibration: CalibrationState = CalibrationState(),
    val pupils: PupilCoordinates = PupilCoordinates(),
    val frameBox: FrameBoxSpec = FrameBoxSpec(),
    val activeEyeTarget: ActiveEyeTarget = ActiveEyeTarget.OD_RIGHT,
    val measurement: OpticalMeasurementResult = OpticalGeometryEngine.computeOpticalMeasurements(
        calibration = CalibrationState(),
        pupils = PupilCoordinates(),
        frameBox = FrameBoxSpec(),
        readingDistanceMm = 400,
    ),
    val profiles: List<OpticalProfileEntity> = emptyList(),
    val history: List<MeasurementHistoryEntity> = emptyList(),
    val activeProfileId: Long = 1L,
    val parsedRx: PrescriptionRecord = PrescriptionRecord(),
    val rxInputText: String = "",
    val isScanningRx: Boolean = false,
    val importedPhoto: ImageBitmap? = null,
    val importedBitmap: Bitmap? = null,
    val preferences: UserPreferences = UserPreferences(),
    val billing: BillingState = BillingState(),
    val cloudAccount: CloudAccountInfo? = null,
    val isSyncingCloud: Boolean = false,
    val activeModal: ActiveModalSheet = ActiveModalSheet.NONE,
    val snackbarMessage: String? = null,
) {
    val isPro: Boolean
        get() = billing.activeTier == AppTier.PRO

    val activeProfile: OpticalProfileEntity?
        get() = profiles.firstOrNull { it.id == activeProfileId } ?: profiles.firstOrNull()
}

private data class RepoSnapshot(
    val profiles: List<OpticalProfileEntity>,
    val history: List<MeasurementHistoryEntity>,
    val preferences: UserPreferences,
    val billing: BillingState,
)

class OptiMillViewModel @JvmOverloads constructor(
    application: Application,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
    private val database: OpticalDatabase = Room.databaseBuilder(
        application,
        OpticalDatabase::class.java,
        "optimill.db",
    ).build(),
    private val prefsRepo: UserPreferencesRepository = UserPreferencesRepository(application),
    private val billingRepo: PlayBillingRepository = PlayBillingRepository(application),
    private val rxScannerRepo: GeminiRxScannerRepository = GeminiRxScannerRepository(application),
    private val cloudVaultRepo: CloudVaultRepository = CloudVaultRepository(application),
) : AndroidViewModel(application) {
    private val dao = database.opticalDao()
    private val json = Json { ignoreUnknownKeys = true }

    private val mutableUiState = MutableStateFlow(restoreInitialUiState(savedStateHandle))
    val uiState: StateFlow<OptiMillUiState> = mutableUiState.asStateFlow()

    init {
        billingRepo.initialize()
        seedDefaultProfileIfEmpty()
        observeFlows()
    }

    private fun seedDefaultProfileIfEmpty() {
        viewModelScope.launch(Dispatchers.IO) {
            val existing = dao.getAllProfiles()
            if (existing.isEmpty()) {
                val app = getApplication<Application>()
                val defaultRx = json.encodeToString(PrescriptionRecord())
                val insertedId = dao.upsertProfile(
                    OpticalProfileEntity(
                        displayName = app.getString(R.string.default_profile_name),
                        relationshipLabel = app.getString(R.string.default_relationship),
                        farPdMm = 63.0,
                        nearPdMm = 59.0,
                        odMonoPdMm = 31.5,
                        osMonoPdMm = 31.5,
                        segmentHeightMm = 18.0,
                        lensWidthMm = 52.0,
                        bridgeMm = 18.0,
                        templeMm = 140.0,
                        lensHeightMm = 41.0,
                        readingDistanceMm = 400,
                        rxJson = defaultRx,
                        notes = app.getString(R.string.default_profile_notes),
                        updatedAtMillis = System.currentTimeMillis(),
                    ),
                )
                dao.upsertHistory(
                    MeasurementHistoryEntity(
                        profileId = insertedId,
                        farPdMm = 63.0,
                        nearPdMm = 59.0,
                        odMonoPdMm = 31.5,
                        osMonoPdMm = 31.5,
                        segmentHeightMm = 18.0,
                        frameCode = "52-18-140",
                        calibrationSource = app.getString(R.string.default_calibration_source),
                        recordedAtMillis = System.currentTimeMillis(),
                    ),
                )
                prefsRepo.setActiveProfileId(insertedId)
            }
        }
    }

    private fun observeFlows() {
        viewModelScope.launch {
            combine(
                dao.observeProfiles(),
                dao.observeHistory(),
                prefsRepo.preferencesFlow,
                billingRepo.state,
            ) { profiles, history, prefs, billing ->
                billingRepo.setDebugPreviewEnabled(prefs.debugProPreview)
                RepoSnapshot(profiles, history, prefs, billing)
            }.collect { snapshot ->
                val resolvedActiveId = snapshot.profiles
                    .firstOrNull { it.id == snapshot.preferences.activeProfileId }
                    ?.id
                    ?: snapshot.profiles.firstOrNull()?.id
                    ?: 1L
                val current = mutableUiState.value
                val computed = OpticalGeometryEngine.computeOpticalMeasurements(
                    calibration = current.calibration,
                    pupils = current.pupils,
                    frameBox = current.frameBox,
                    readingDistanceMm = snapshot.preferences.readingDistanceMm,
                )
                mutableUiState.update {
                    it.copy(
                        profiles = snapshot.profiles,
                        history = snapshot.history,
                        activeProfileId = resolvedActiveId,
                        preferences = snapshot.preferences,
                        billing = snapshot.billing,
                        measurement = computed,
                        cloudAccount = cloudVaultRepo.currentAccount(),
                    )
                }
            }
        }
    }

    fun selectStep(step: WorkbenchStep) {
        savedStateHandle["step"] = step.name
        mutableUiState.update { it.copy(currentStep = step) }
    }

    fun refreshBilling() {
        billingRepo.refreshPurchases()
    }

    fun updateCalibration(
        leftNorm: Float = uiState.value.calibration.cardLeftNorm,
        rightNorm: Float = uiState.value.calibration.cardRightNorm,
        canvasWidthPx: Float = uiState.value.calibration.canvasWidthPx,
        reference: CalibrationReference = uiState.value.calibration.reference,
        tiltDegrees: Float = uiState.value.calibration.tiltDegrees,
        resetRig: Boolean = false,
    ) {
        mutableUiState.update { state ->
            val nextCal = if (resetRig) {
                CalibrationState(canvasWidthPx = state.calibration.canvasWidthPx)
            } else {
                state.calibration.copy(
                    cardLeftNorm = leftNorm.coerceIn(0.05f, 0.85f),
                    cardRightNorm = rightNorm.coerceIn(0.15f, 0.95f),
                    canvasWidthPx = max(canvasWidthPx, 100f),
                    reference = reference,
                    tiltDegrees = tiltDegrees.coerceIn(0f, 15f),
                )
            }
            val nextState = if (resetRig) {
                state.copy(
                    calibration = nextCal,
                    pupils = PupilCoordinates(),
                    importedPhoto = null,
                    importedBitmap = null,
                )
            } else {
                state.copy(calibration = nextCal)
            }
            val computed = recomputeUiState(nextState)
            persistTransientState(savedStateHandle, computed)
            computed
        }
    }

    fun selectEyeTarget(target: ActiveEyeTarget) {
        mutableUiState.update { it.copy(activeEyeTarget = target) }
    }

    fun movePupilTarget(
        target: ActiveEyeTarget,
        deltaXNorm: Float,
        deltaYNorm: Float,
    ) {
        mutableUiState.update { state ->
            val p = state.pupils
            val updated = when (target) {
                ActiveEyeTarget.OD_RIGHT -> p.copy(
                    odXNorm = (p.odXNorm + deltaXNorm).coerceIn(0.10f, p.bridgeCenterNorm - 0.04f),
                    odYNorm = (p.odYNorm + deltaYNorm).coerceIn(0.20f, 0.65f),
                )
                ActiveEyeTarget.OS_LEFT -> p.copy(
                    osXNorm = (p.osXNorm + deltaXNorm).coerceIn(p.bridgeCenterNorm + 0.04f, 0.90f),
                    osYNorm = (p.osYNorm + deltaYNorm).coerceIn(0.20f, 0.65f),
                )
                ActiveEyeTarget.BRIDGE -> p.copy(
                    bridgeCenterNorm = (p.bridgeCenterNorm + deltaXNorm).coerceIn(
                        p.odXNorm + 0.04f,
                        p.osXNorm - 0.04f,
                    ),
                )
            }
            val computed = recomputeUiState(state.copy(activeEyeTarget = target, pupils = updated))
            persistTransientState(savedStateHandle, computed)
            computed
        }
    }

    fun updateFrameBox(
        lensWidthMm: Double = uiState.value.frameBox.lensWidthMm,
        bridgeMm: Double = uiState.value.frameBox.bridgeMm,
        templeMm: Double = uiState.value.frameBox.templeMm,
        lensHeightMm: Double = uiState.value.frameBox.lensHeightMm,
        lowerRimYNorm: Float = uiState.value.frameBox.lowerRimYNorm,
        codeOverride: String? = null,
    ) {
        val parsed = codeOverride?.let { OpticalGeometryEngine.parseFrameCode(it) }
        mutableUiState.update { state ->
            val nextBox = parsed?.copy(lowerRimYNorm = state.frameBox.lowerRimYNorm)
                ?: state.frameBox.copy(
                    lensWidthMm = lensWidthMm.coerceIn(38.0, 66.0),
                    bridgeMm = bridgeMm.coerceIn(12.0, 26.0),
                    templeMm = templeMm.coerceIn(115.0, 160.0),
                    lensHeightMm = lensHeightMm.coerceIn(28.0, 54.0),
                    lowerRimYNorm = lowerRimYNorm.coerceIn(0.49f, 0.78f),
                    presetLabel = "${lensWidthMm.toInt()}-${bridgeMm.toInt()}-${templeMm.toInt()}",
                )
            val computed = recomputeUiState(state.copy(frameBox = nextBox))
            persistTransientState(savedStateHandle, computed)
            computed
        }
    }

    fun saveCurrentMeasurement() {
        viewModelScope.launch(Dispatchers.IO) {
            val state = mutableUiState.value
            val active = state.activeProfile
            val now = System.currentTimeMillis()
            val rxEncoded = json.encodeToString(state.parsedRx)
            val profileToSave = active?.copy(
                farPdMm = state.measurement.farPdMm,
                nearPdMm = state.measurement.nearPdMm,
                odMonoPdMm = state.measurement.odMonoPdMm,
                osMonoPdMm = state.measurement.osMonoPdMm,
                segmentHeightMm = state.measurement.segmentHeightMm,
                lensWidthMm = state.frameBox.lensWidthMm,
                bridgeMm = state.frameBox.bridgeMm,
                templeMm = state.frameBox.templeMm,
                lensHeightMm = state.frameBox.lensHeightMm,
                readingDistanceMm = state.preferences.readingDistanceMm,
                rxJson = rxEncoded,
                updatedAtMillis = now,
            ) ?: OpticalProfileEntity(
                displayName = getApplication<Application>().getString(R.string.default_profile_name),
                relationshipLabel = getApplication<Application>().getString(R.string.default_relationship),
                farPdMm = state.measurement.farPdMm,
                nearPdMm = state.measurement.nearPdMm,
                odMonoPdMm = state.measurement.odMonoPdMm,
                osMonoPdMm = state.measurement.osMonoPdMm,
                segmentHeightMm = state.measurement.segmentHeightMm,
                lensWidthMm = state.frameBox.lensWidthMm,
                bridgeMm = state.frameBox.bridgeMm,
                templeMm = state.frameBox.templeMm,
                lensHeightMm = state.frameBox.lensHeightMm,
                readingDistanceMm = state.preferences.readingDistanceMm,
                rxJson = rxEncoded,
                notes = "",
                updatedAtMillis = now,
            )

            val savedProfileId = dao.upsertProfile(profileToSave).let { rowId ->
                if (active != null && active.id > 0L) active.id else rowId
            }
            dao.upsertHistory(
                MeasurementHistoryEntity(
                    profileId = savedProfileId,
                    farPdMm = state.measurement.farPdMm,
                    nearPdMm = state.measurement.nearPdMm,
                    odMonoPdMm = state.measurement.odMonoPdMm,
                    osMonoPdMm = state.measurement.osMonoPdMm,
                    segmentHeightMm = state.measurement.segmentHeightMm,
                    frameCode = state.frameBox.presetLabel,
                    calibrationSource = state.calibration.sourceLabel,
                    recordedAtMillis = now,
                ),
            )
            runCatching { OptiMillPdWidget().updateAll(getApplication()) }
            mutableUiState.update {
                it.copy(
                    snackbarMessage = getApplication<Application>().getString(R.string.msg_measurement_saved),
                )
            }
        }
    }

    fun selectProfile(profileId: Long) {
        viewModelScope.launch {
            prefsRepo.setActiveProfileId(profileId)
            val profile = mutableUiState.value.profiles.firstOrNull { it.id == profileId } ?: return@launch
            val parsedRx = runCatching {
                json.decodeFromString<PrescriptionRecord>(profile.rxJson)
            }.getOrDefault(PrescriptionRecord())
            mutableUiState.update { state ->
                recomputeUiState(
                    state.copy(
                        activeProfileId = profileId,
                        frameBox = state.frameBox.copy(
                            lensWidthMm = profile.lensWidthMm,
                            bridgeMm = profile.bridgeMm,
                            templeMm = profile.templeMm,
                            lensHeightMm = profile.lensHeightMm,
                            presetLabel = "${profile.lensWidthMm.toInt()}-${profile.bridgeMm.toInt()}-${profile.templeMm.toInt()}",
                        ),
                        parsedRx = parsedRx,
                    ),
                )
            }
        }
    }

    fun addFamilyProfile(name: String, relationship: String) {
        val state = mutableUiState.value
        if (!state.isPro && state.profiles.size >= 1) {
            mutableUiState.update { it.copy(activeModal = ActiveModalSheet.PRO) }
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            val cleanName = name.trim().ifBlank { "Family Member" }.take(40)
            val cleanRel = relationship.trim().ifBlank { "Family" }.take(24)
            val newId = dao.upsertProfile(
                OpticalProfileEntity(
                    displayName = cleanName,
                    relationshipLabel = cleanRel,
                    farPdMm = state.measurement.farPdMm,
                    nearPdMm = state.measurement.nearPdMm,
                    odMonoPdMm = state.measurement.odMonoPdMm,
                    osMonoPdMm = state.measurement.osMonoPdMm,
                    segmentHeightMm = state.measurement.segmentHeightMm,
                    lensWidthMm = state.frameBox.lensWidthMm,
                    bridgeMm = state.frameBox.bridgeMm,
                    templeMm = state.frameBox.templeMm,
                    lensHeightMm = state.frameBox.lensHeightMm,
                    readingDistanceMm = state.preferences.readingDistanceMm,
                    rxJson = json.encodeToString(state.parsedRx),
                    notes = "",
                    updatedAtMillis = System.currentTimeMillis(),
                ),
            )
            prefsRepo.setActiveProfileId(newId)
            mutableUiState.update {
                it.copy(
                    activeModal = ActiveModalSheet.NONE,
                    snackbarMessage = getApplication<Application>().getString(R.string.msg_profile_created),
                )
            }
        }
    }

    fun deleteProfile(profileId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            if (mutableUiState.value.profiles.size <= 1) {
                mutableUiState.update {
                    it.copy(
                        snackbarMessage = getApplication<Application>().getString(R.string.msg_keep_one_profile),
                    )
                }
                return@launch
            }
            dao.deleteProfileById(profileId)
        }
    }

    fun importPhotoFromUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val decoded = decodeSampledBitmap(getApplication(), uri)
            if (decoded != null) {
                mutableUiState.update { state ->
                    state.copy(
                        importedBitmap = decoded,
                        importedPhoto = decoded.asImageBitmap(),
                        calibration = state.calibration.copy(
                            sourceLabel = getApplication<Application>().getString(R.string.source_photo_picker),
                        ),
                        snackbarMessage = getApplication<Application>().getString(R.string.msg_photo_imported),
                    )
                }
            } else {
                mutableUiState.update {
                    it.copy(snackbarMessage = getApplication<Application>().getString(R.string.msg_photo_failed))
                }
            }
        }
    }

    fun applyCapturedBitmap(bitmap: Bitmap?) {
        if (bitmap == null) return
        mutableUiState.update { state ->
            state.copy(
                importedBitmap = bitmap,
                importedPhoto = bitmap.asImageBitmap(),
                calibration = state.calibration.copy(
                    sourceLabel = getApplication<Application>().getString(R.string.source_camera_capture),
                ),
            )
        }
    }

    fun updateRxInputText(text: String) {
        val clipped = text.take(600)
        savedStateHandle["rx_input"] = clipped
        mutableUiState.update { it.copy(rxInputText = clipped) }
    }

    fun runGeminiRxScan() {
        val state = mutableUiState.value
        if (state.isScanningRx) return
        viewModelScope.launch {
            mutableUiState.update { it.copy(isScanningRx = true) }
            val record = rxScannerRepo.parseRxOrFrame(
                rawNotes = state.rxInputText,
                bitmap = state.importedBitmap,
            )
            val parsedBox = OpticalGeometryEngine.parseFrameCode(record.frameCode)
            mutableUiState.update { current ->
                val updatedBox = parsedBox?.copy(lowerRimYNorm = current.frameBox.lowerRimYNorm)
                    ?: current.frameBox
                recomputeUiState(
                    current.copy(
                        isScanningRx = false,
                        parsedRx = record,
                        frameBox = updatedBox,
                        snackbarMessage = getApplication<Application>().getString(R.string.msg_rx_parsed),
                    ),
                )
            }
        }
    }

    fun onSettingsIntent(intent: SettingsIntent) {
        viewModelScope.launch {
            when (intent) {
                is SettingsIntent.DynamicColor -> prefsRepo.setDynamicColor(intent.enabled)
                is SettingsIntent.Theme -> prefsRepo.setThemeMode(intent.mode)
                is SettingsIntent.ReadingDistance -> prefsRepo.setReadingDistanceMm(intent.distanceMm)
                is SettingsIntent.DebugProPreview -> prefsRepo.setDebugProPreview(intent.enabled)
            }
        }
    }

    fun onCloudIntent(intent: CloudIntent) {
        when (intent) {
            is CloudIntent.SignIn -> viewModelScope.launch {
                mutableUiState.update { it.copy(isSyncingCloud = true) }
                cloudVaultRepo.signInWithGoogle(intent.activity)
                    .onSuccess { account ->
                        prefsRepo.updateCloudSyncMeta(account.email, System.currentTimeMillis())
                        mutableUiState.update {
                            it.copy(
                                isSyncingCloud = false,
                                cloudAccount = account,
                                snackbarMessage = getApplication<Application>().getString(R.string.msg_cloud_connected),
                            )
                        }
                    }
                    .onFailure { err ->
                        mutableUiState.update {
                            it.copy(
                                isSyncingCloud = false,
                                snackbarMessage = err.message
                                    ?: getApplication<Application>().getString(R.string.msg_cloud_unavailable),
                            )
                        }
                    }
            }
            CloudIntent.SyncNow -> {
                val state = mutableUiState.value
                if (!state.isPro) {
                    mutableUiState.update { it.copy(activeModal = ActiveModalSheet.PRO) }
                    return
                }
                viewModelScope.launch {
                    mutableUiState.update { it.copy(isSyncingCloud = true) }
                    cloudVaultRepo.syncProfiles(toBackupModels(state.profiles, json))
                        .onSuccess { count ->
                            val email = cloudVaultRepo.currentAccount()?.email.orEmpty()
                            prefsRepo.updateCloudSyncMeta(email, System.currentTimeMillis())
                            mutableUiState.update {
                                it.copy(
                                    isSyncingCloud = false,
                                    snackbarMessage = getApplication<Application>().getString(
                                        R.string.msg_cloud_synced_count,
                                        count,
                                    ),
                                )
                            }
                        }
                        .onFailure { err ->
                            mutableUiState.update {
                                it.copy(
                                    isSyncingCloud = false,
                                    snackbarMessage = err.message
                                        ?: getApplication<Application>().getString(R.string.msg_cloud_unavailable),
                                )
                            }
                        }
                }
            }
            CloudIntent.SignOut -> {
                cloudVaultRepo.signOut()
                viewModelScope.launch {
                    prefsRepo.updateCloudSyncMeta("", 0L)
                    mutableUiState.update { it.copy(cloudAccount = null) }
                }
            }
        }
    }

    fun launchPlayPurchase(activity: Activity, planType: ProPlanType) {
        billingRepo.launchPurchase(activity, planType)
    }

    fun restorePlayPurchases() {
        billingRepo.restorePurchases()
    }

    fun setActiveModal(sheet: ActiveModalSheet) {
        savedStateHandle["modal"] = sheet.name
        mutableUiState.update { it.copy(activeModal = sheet) }
    }

    fun clearSnackbar() {
        mutableUiState.update { it.copy(snackbarMessage = null) }
    }

    fun buildExportPayloads(): Triple<String, String, ByteArray> {
        val state = uiState.value
        val name = state.activeProfile?.displayName
            ?: getApplication<Application>().getString(R.string.default_profile_name)
        val plain = OpticalExportFormatter.formatPlainTextSummary(
            profileName = name,
            result = state.measurement,
            frame = state.frameBox,
        )
        val csv = OpticalExportFormatter.buildCsvReport(toBackupModels(state.profiles, json))
        val pdf = OpticalPdfExporter.buildOpticianSheetPdf(
            profileName = name,
            result = state.measurement,
            frame = state.frameBox,
            rx = state.parsedRx,
        )
        return Triple(plain, csv, pdf)
    }

    override fun onCleared() {
        super.onCleared()
        billingRepo.endConnection()
    }
}

private fun restoreInitialUiState(handle: SavedStateHandle): OptiMillUiState {
    val step = handle.get<String>("step")
        ?.let { runCatching { WorkbenchStep.valueOf(it) }.getOrNull() }
        ?: WorkbenchStep.CALIBRATE
    val modal = handle.get<String>("modal")
        ?.let { runCatching { ActiveModalSheet.valueOf(it) }.getOrNull() }
        ?: ActiveModalSheet.NONE
    val ref = handle.get<String>("cal_ref")
        ?.let { runCatching { CalibrationReference.valueOf(it) }.getOrNull() }
        ?: CalibrationReference.ID1_CARD
    val calibration = CalibrationState(
        reference = ref,
        cardLeftNorm = handle.get<Float>("cal_left") ?: 0.22f,
        cardRightNorm = handle.get<Float>("cal_right") ?: 0.78f,
        tiltDegrees = handle.get<Float>("cal_tilt") ?: 0f,
    )
    val pupils = PupilCoordinates(
        odXNorm = handle.get<Float>("od_x") ?: 0.37f,
        odYNorm = handle.get<Float>("od_y") ?: 0.44f,
        osXNorm = handle.get<Float>("os_x") ?: 0.63f,
        osYNorm = handle.get<Float>("os_y") ?: 0.44f,
        bridgeCenterNorm = handle.get<Float>("bridge_x") ?: 0.50f,
    )
    val a = handle.get<Double>("frame_a") ?: 52.0
    val dbl = handle.get<Double>("frame_dbl") ?: 18.0
    val temple = handle.get<Double>("frame_temple") ?: 140.0
    val frameBox = FrameBoxSpec(
        lensWidthMm = a,
        bridgeMm = dbl,
        templeMm = temple,
        lensHeightMm = handle.get<Double>("frame_b") ?: 41.0,
        lowerRimYNorm = handle.get<Float>("frame_rim") ?: 0.57f,
        presetLabel = "${a.toInt()}-${dbl.toInt()}-${temple.toInt()}",
    )
    return OptiMillUiState(
        currentStep = step,
        calibration = calibration,
        pupils = pupils,
        frameBox = frameBox,
        rxInputText = handle.get<String>("rx_input") ?: "",
        activeModal = modal,
        measurement = OpticalGeometryEngine.computeOpticalMeasurements(
            calibration = calibration,
            pupils = pupils,
            frameBox = frameBox,
            readingDistanceMm = 400,
        ),
    )
}

private fun persistTransientState(handle: SavedStateHandle, state: OptiMillUiState) {
    handle["step"] = state.currentStep.name
    handle["cal_ref"] = state.calibration.reference.name
    handle["cal_left"] = state.calibration.cardLeftNorm
    handle["cal_right"] = state.calibration.cardRightNorm
    handle["cal_tilt"] = state.calibration.tiltDegrees
    handle["od_x"] = state.pupils.odXNorm
    handle["od_y"] = state.pupils.odYNorm
    handle["os_x"] = state.pupils.osXNorm
    handle["os_y"] = state.pupils.osYNorm
    handle["bridge_x"] = state.pupils.bridgeCenterNorm
    handle["frame_a"] = state.frameBox.lensWidthMm
    handle["frame_dbl"] = state.frameBox.bridgeMm
    handle["frame_temple"] = state.frameBox.templeMm
    handle["frame_b"] = state.frameBox.lensHeightMm
    handle["frame_rim"] = state.frameBox.lowerRimYNorm
}

private fun recomputeUiState(state: OptiMillUiState): OptiMillUiState {
    val measurement = OpticalGeometryEngine.computeOpticalMeasurements(
        calibration = state.calibration,
        pupils = state.pupils,
        frameBox = state.frameBox,
        readingDistanceMm = state.preferences.readingDistanceMm,
    )
    return state.copy(measurement = measurement)
}

private fun decodeSampledBitmap(app: Application, uri: Uri): Bitmap? = runCatching {
    val resolver = app.contentResolver
    val rawBytes = resolver.openInputStream(uri)?.use { stream ->
        val bytes = stream.readBytes()
        if (bytes.size > 12 * 1024 * 1024) null else bytes
    } ?: return@runCatching null

    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
    var sample = 1
    while (bounds.outWidth / sample > 1280 || bounds.outHeight / sample > 1280) {
        sample *= 2
    }
    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
    BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, opts)
}.getOrNull()

private fun toBackupModels(
    entities: List<OpticalProfileEntity>,
    json: Json,
): List<OpticalProfileBackup> = entities.map { entity ->
    val rx = runCatching {
        json.decodeFromString<PrescriptionRecord>(entity.rxJson)
    }.getOrDefault(PrescriptionRecord())
    OpticalProfileBackup(
        id = entity.id,
        displayName = entity.displayName,
        relationshipLabel = entity.relationshipLabel,
        farPdMm = entity.farPdMm,
        nearPdMm = entity.nearPdMm,
        odMonoPdMm = entity.odMonoPdMm,
        osMonoPdMm = entity.osMonoPdMm,
        segmentHeightMm = entity.segmentHeightMm,
        lensWidthMm = entity.lensWidthMm,
        bridgeMm = entity.bridgeMm,
        templeMm = entity.templeMm,
        lensHeightMm = entity.lensHeightMm,
        readingDistanceMm = entity.readingDistanceMm,
        rx = rx,
        notes = entity.notes,
        updatedAtMillis = entity.updatedAtMillis,
    )
}

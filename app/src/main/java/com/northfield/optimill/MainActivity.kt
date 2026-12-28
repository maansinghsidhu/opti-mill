package com.northfield.optimill

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.optimill.domain.WorkbenchStep
import com.northfield.optimill.ui.ActiveModalSheet
import com.northfield.optimill.ui.CloudIntent
import com.northfield.optimill.ui.OptiMillViewModel
import com.northfield.optimill.ui.SettingsIntent
import com.northfield.optimill.ui.components.LabSettingsSheet
import com.northfield.optimill.ui.components.NewFamilyProfileDialog
import com.northfield.optimill.ui.components.ProPaywallSheet
import com.northfield.optimill.ui.components.RxScannerModalSheet
import com.northfield.optimill.ui.screens.OptiMillWorkbenchScreen
import com.northfield.optimill.ui.screens.WorkbenchCallbacks
import com.northfield.optimill.ui.theme.OptiMillTheme
import java.io.IOException

class MainActivity : ComponentActivity() {
    private val viewModel: OptiMillViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        if (savedInstanceState == null) {
            handleIncomingIntent(intent)
        }

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            val photoPickerLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickVisualMedia(),
            ) { uri ->
                if (uri != null) {
                    viewModel.importPhotoFromUri(uri)
                }
            }

            val cameraLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.TakePicturePreview(),
            ) { bitmap ->
                viewModel.applyCapturedBitmap(bitmap)
            }

            val cameraPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission(),
            ) { granted ->
                if (granted) {
                    cameraLauncher.launch(null)
                }
            }

            val csvExportLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.CreateDocument("text/csv"),
            ) { uri ->
                if (uri != null) {
                    val (_, csv, _) = viewModel.buildExportPayloads()
                    writeBytesToUri(uri, csv.toByteArray(Charsets.UTF_8))
                }
            }

            val pdfExportLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.CreateDocument("application/pdf"),
            ) { uri ->
                if (uri != null) {
                    val (_, _, pdfBytes) = viewModel.buildExportPayloads()
                    writeBytesToUri(uri, pdfBytes)
                }
            }

            OptiMillTheme(
                themeMode = state.preferences.themeMode,
                dynamicColor = state.preferences.dynamicColorEnabled,
            ) {
                OptiMillWorkbenchScreen(
                    state = state,
                    callbacks = WorkbenchCallbacks(
                        onSelectStep = viewModel::selectStep,
                        onUpdateCalibrationBounds = { l, r, w ->
                            viewModel.updateCalibration(leftNorm = l, rightNorm = r, canvasWidthPx = w)
                        },
                        onSelectReference = { ref -> viewModel.updateCalibration(reference = ref) },
                        onUpdateTilt = { tilt -> viewModel.updateCalibration(tiltDegrees = tilt) },
                        onPickPhoto = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        },
                        onCapturePhoto = {
                            val hasCam = ContextCompat.checkSelfPermission(
                                this@MainActivity,
                                Manifest.permission.CAMERA,
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasCam) {
                                cameraLauncher.launch(null)
                            } else {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        onResetRig = { viewModel.updateCalibration(resetRig = true) },
                        onSelectEyeTarget = viewModel::selectEyeTarget,
                        onNudgeTarget = { dx, dy ->
                            viewModel.movePupilTarget(state.activeEyeTarget, dx, dy)
                        },
                        onDragLoupe = viewModel::movePupilTarget,
                        onUpdateFrameBox = { a, dbl, t, b, rim ->
                            viewModel.updateFrameBox(
                                lensWidthMm = a,
                                bridgeMm = dbl,
                                templeMm = t,
                                lensHeightMm = b,
                                lowerRimYNorm = rim,
                            )
                        },
                        onApplyFrameCode = { code -> viewModel.updateFrameBox(codeOverride = code) },
                        onSaveMeasurement = viewModel::saveCurrentMeasurement,
                        onShareSummary = {
                            val (plain, _, _) = viewModel.buildExportPayloads()
                            shareTextSummary(plain)
                        },
                        onSelectProfile = viewModel::selectProfile,
                        onDeleteProfile = viewModel::deleteProfile,
                        onExportPdf = { pdfExportLauncher.launch("optimill_optician_sheet.pdf") },
                        onExportCsv = { csvExportLauncher.launch("optimill_profiles.csv") },
                        onOpenModal = viewModel::setActiveModal,
                        onClearSnackbar = viewModel::clearSnackbar,
                    ),
                )

                when (state.activeModal) {
                    ActiveModalSheet.PRO -> ProPaywallSheet(
                        state = state,
                        onSelectPlan = { plan -> viewModel.launchPlayPurchase(this@MainActivity, plan) },
                        onRestorePurchases = viewModel::restorePlayPurchases,
                        onDismiss = { viewModel.setActiveModal(ActiveModalSheet.NONE) },
                    )
                    ActiveModalSheet.SETTINGS -> LabSettingsSheet(
                        state = state,
                        onSetThemeMode = { viewModel.onSettingsIntent(SettingsIntent.Theme(it)) },
                        onSetDynamicColor = {
                            viewModel.onSettingsIntent(SettingsIntent.DynamicColor(it))
                        },
                        onSetReadingDistance = {
                            viewModel.onSettingsIntent(SettingsIntent.ReadingDistance(it))
                        },
                        onSetDebugProPreview = {
                            viewModel.onSettingsIntent(SettingsIntent.DebugProPreview(it))
                        },
                        onCloudSignIn = {
                            viewModel.onCloudIntent(CloudIntent.SignIn(this@MainActivity))
                        },
                        onCloudSyncNow = { viewModel.onCloudIntent(CloudIntent.SyncNow) },
                        onCloudSignOut = { viewModel.onCloudIntent(CloudIntent.SignOut) },
                        onDismiss = { viewModel.setActiveModal(ActiveModalSheet.NONE) },
                    )
                    ActiveModalSheet.RX_SCAN -> RxScannerModalSheet(
                        state = state,
                        onRxTextChange = viewModel::updateRxInputText,
                        onPickPhoto = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        },
                        onRunScan = viewModel::runGeminiRxScan,
                        onDismiss = { viewModel.setActiveModal(ActiveModalSheet.NONE) },
                    )
                    ActiveModalSheet.NEW_PROFILE -> NewFamilyProfileDialog(
                        onCreate = viewModel::addFamilyProfile,
                        onDismiss = { viewModel.setActiveModal(ActiveModalSheet.NONE) },
                    )
                    ActiveModalSheet.NONE -> Unit
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshBilling()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        when (intent.action) {
            ACTION_SHORTCUT_FRAME_FIT -> viewModel.selectStep(WorkbenchStep.FRAME_FIT)
            ACTION_SHORTCUT_SCAN_RX -> viewModel.setActiveModal(ActiveModalSheet.RX_SCAN)
            Intent.ACTION_SEND -> {
                val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(Intent.EXTRA_STREAM)
                }
                if (uri != null) {
                    viewModel.importPhotoFromUri(uri)
                }
            }
            Intent.ACTION_VIEW -> {
                intent.data?.let { viewModel.importPhotoFromUri(it) }
            }
        }
    }

    private fun shareTextSummary(summary: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, summary)
        }
        startActivity(Intent.createChooser(sendIntent, getString(R.string.share_order_chooser)))
    }

    private fun writeBytesToUri(uri: Uri, bytes: ByteArray) {
        try {
            contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
        } catch (_: IOException) {
            // Document write failure handled cleanly without crashing
        }
    }

    companion object {
        const val ACTION_SHORTCUT_FRAME_FIT = "com.northfield.optimill.action.FRAME_FIT"
        const val ACTION_SHORTCUT_SCAN_RX = "com.northfield.optimill.action.SCAN_RX"
    }
}

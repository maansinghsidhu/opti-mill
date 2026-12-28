# OptiMill — PD & フレーム定規 (日本語)

**OptiMill** (`com.northfield.optimill`)は、臨床的な精度で眼鏡を注文するために**Northfield Software LTD**によって開発された、Android用のオフラインファーストの光学式瞳孔間距離（PD）、遠近両用アイポイント、ANSIフレームフィット測定ワークベンチです。

## 主な機能
- **カード幅パースペクティブロック：** ISO/IEC 7810 ID-1カード（`85.60 mm`）、リファレンス用コイン（`24.26 mm`）、または`50.00 mm`定規のスパンに対し、パースペクティブ傾斜補正を備えた平面ミリメートルスケーリング。
- **6倍拡大サブミリ瞳孔ルーペ：** OD（右）、OS（左）、鼻梁アライメント用のインタラクティブなスプリットCompose `Canvas`レチクル（`0.5 mm`バーニア目盛り、触覚ハプティクス、`0.1 mm`精密Dパッド微調整付き）。
- **プログレッシブアイポイントとANSIフレームフィットラボ：** 下リムのアイポイント、フレームPD（`A + DBL`）、眼球ごとの偏心、および臨床的フィット判定を測定。
- **アカウント不要のオフライン処理とフォトピッカーインポート：** すべてのコアPDおよびフレームフィット計算は、ログイン、広告、ペイウォールなしでローカルに実行されます。
- **OptiMill Pro (Google Play Billing v8)：** Gemini 2.5 Flashマルチモーダル処方箋・テンプル刻印OCR、無制限の家族用光学プロファイル、眼鏡士用ブランド付きPDFエクスポート、カスタム読書距離コンバージェンスプリセット、オプショナルなテナント分離クラウドVault同期をアンロックします。

## アーキテクチャとビルド
- **言語とUI：** Kotlin、Jetpack Compose、Material 3（`Precision Optometry Lab`パレット、等幅数字）、Jetpack Glanceホーム画面ウィジェット。
- **永続化：** Room (`exportSchema = true`) + DataStore Preferences。
- **クラウドとAI (オプショナル / Pro)：** Firebase AI Logic (`gemini-2.5-flash`)、Google Credential Manager + マルチテナントFirebase Auth (`opti-mill-v4zb0`)、名前付きCloud Firestore (`opti-mill`)。
- **SDKターゲット：** `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17。

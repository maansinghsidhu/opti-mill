# プライバシーポリシー — OptiMill (`com.northfield.optimill`)

**発効日:** 2026年12月28日  
**開発者:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**連絡先:** maanindersinghsidhu@gmail.com  
**ウェブ参照:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#opti-mill

## 1. ローカルファーストの光学処理
OptiMillは、瞳孔間距離（PD）、単眼OD/OSの対称性、プログレッシブアイポイント、ANSIフレームフィット比率をデバイス上で完全に計算します。アカウント登録は不要であり、広告SDKやサードパーティの行動分析はOptiMillに一切含まれていません。

## 2. カメラとフォトピッカーへのアクセス
- **Androidフォトピッカー:** 校正リグまたはRxスキャナーに読み込むために選択した単一の写真に対してのみ、一度限りの読み取りアクセスを付与します。
- **カメラ (`android.permission.CAMERA`):** 校正写真や処方箋写真を明示的に撮影することを選択した場合にのみ使用されます。エクスポートまたはProクラウド同期アクションを明示的に呼び出さない限り、写真は揮発性メモリまたはローカルアプリストレージにとどまります。

## 3. オプショナルなProサービス
- **Google Play Billing:** サブスクリプションおよび買い切り購入は、Google Playによって安全に処理されます。
- **Gemini 2.5 Flash処方箋OCR (Pro):** 処方箋またはフレームアームのOCRをトリガーすると、送信された処方箋テキストまたは選択された写真のみがFirebase AI Logicを介して送信され、構造化された光学パラメータが解析されます。
- **オプショナルなクラウド光学Vault (Pro):** ラボ設定でGoogle Credential Managerを使用してサインインすることを選択した場合、光学プロファイルはCloud Firestore内のテナントスコープのユーザーレコード（`users/{uid}`）の下に保存されます。いつでもサインアウトしたり、プロファイルを削除したりできます。

## 4. データの出力と削除
測定結果をプレーンテキスト、CSV、または眼鏡士向けの検証済みPDFシートとしてエクスポートしたり、Vaultタブ内で保存されたプロファイルを直接削除したりできます。データの削除やサポートのお問い合わせは、maanindersinghsidhu@gmail.com までメールでお問い合わせください。

# 隐私政策 — OptiMill (`com.northfield.optimill`)

**生效日期：** 2026年12月28日  
**开发商：** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**联系邮箱：** maanindersinghsidhu@gmail.com  
**网页参考：** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#opti-mill

## 1. 本地优先的光学处理
OptiMill 在您的设备上完全本地计算瞳距（PD）、单眼 OD/OS 对称性、渐进配镜高度以及 ANSI 镜架适配比例。OptiMill 无需注册账号，亦未捆绑任何广告 SDK 或第三方行为分析工具。

## 2. 相机与照片选择器访问
- **Android 照片选择器：** 仅对您选择加载到校准台或处方扫描器中的单张图片授予一次性读取权限。
- **相机 (`android.permission.CAMERA`)：** 仅在您明确选择拍摄校准或处方照片时使用。照片保留在临时内存或本地应用存储中，除非您主动触发导出或 Pro 云同步操作。

## 3. 可选的 Pro 服务
- **Google Play Billing：** 订阅和终身买断购买由 Google Play 安全处理。
- **Gemini 2.5 Flash 处方 OCR (Pro)：** 当您触发处方单或镜架钢印 OCR 时，仅会将提交的处方文本或选定的照片通过 Firebase AI Logic 传输，以解析结构化光学参数。
- **可选云端光学 Vault (Pro)：** 如果您选择在实验室设置中使用 Google Credential Manager 登录，您的光学档案将存储在 Cloud Firestore 中专属的租户用户记录（`users/{uid}`）下。您可以随时退出登录或删除档案。

## 4. 数据导出与删除
您可以将测量结果导出为纯文本、CSV 或配镜师专属验证 PDF 报告，也可以直接在 Vault 标签页内删除保存的档案。如需数据删除或支持咨询，请发送电子邮件至 maanindersinghsidhu@gmail.com。

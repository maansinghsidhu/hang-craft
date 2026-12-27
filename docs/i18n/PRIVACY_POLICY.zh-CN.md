# 隐私政策 — HangCraft (`com.northfield.hangcraft`)

**生效日期：** 2026年12月27日  
**开发者：** Northfield Software LTD (Maani Singh)  
**注册地址：** 89 Queens Head Road, Birmingham, UK  
**联系邮箱：** maanindersinghsidhu@gmail.com  
**在线政策网址：** [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hang-craft](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hang-craft)

## 1. 离线优先与零追踪承诺
HangCraft 旨在** 100% 离线**运行核心画廊墙面测量、57 英寸视平线中心线对齐、锯齿/钢丝/D 形环钉子坐标求解以及蓝图分享，且**无任何广告 SDK** 和**无第三方行为分析**。

## 2. 设备权限与照片选择器
- **相机 (`android.permission.CAMERA`)**：仅在您启用可选的实时 CameraX 墙面背景进行光学比例校准时专门使用。相机画面严格保留在易失性设备内存中，绝不会被记录或上传。
- **Android 照片选择器与分享目标**：您选择或分享到 HangCraft 中的艺术品照片通过受范围限制的 Android 内容 URI 进行访问，并留在您的本地设备上。

## 3. 可选的 Pro 云功能
- **Google Play 结算**：订阅和终身解锁直接由 Google Play 处理。HangCraft 从不收集或存储您的支付卡详细信息。
- **可选的 Google 登录与云 Firestore 同步**：仅当您在“工作室设置与同步”中明确登录时，您保存的墙面布局项目才会经过传输加密并存储在您的私有租户隔离 Firestore 工作空间（`fleet-02-maani` / 数据库 `hang-craft`）中，以便您可以在自己的设备之间进行备份和恢复。
- **可选的 Gemini 2.5 Flash 墙面策展人 (Pro)**：仅当您明确点击“点评墙面”或“分析房间照片”时，您选择的墙面尺寸和可选的房间照片才会通过 Firebase AI Logic 发送给 Google Gemini，其目的仅为了返回布局和卡纸建议。

## 4. 数据保留与删除
所有本地墙面项目均存放在您设备的私有 Room 数据库中，您可以随时将其删除或导出为 JSON。若要请求删除可选的云同步墙面记录，请发送电子邮件至 `maanindersinghsidhu@gmail.com`。

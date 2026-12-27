# HangCraft (`com.northfield.hangcraft`)

HangCraft 是一款专为零营销有机下载而设计的离线优先专业画廊墙面布局工作室及精密钉子坐标计算 Android 应用。

## 架构与功能

- **空间平移/缩放画布工作室**：采用 Jetpack Compose 图形与多点触控手势检测器构建，允许用户在可定制的墙面尺寸上以像素级精度排列装裱艺术品。
- **博物馆 57 英寸视平线中心线规则**：根据专业画廊标准（从地面到相框中心线 57 英寸 / 145 厘米）自动计算最佳悬挂高度。
- **五金钉子坐标引擎**：针对锯齿挂钩、钢丝挂钩、D 形环支架以及双点固定件的精确偏移数学模型。即时输出相对于墙面左上角或地面参考的精确钉子 X/Y 坐标。
- **相机墙面校准**：使用 CameraX 和参考测量物体（信用卡、卷尺或 AR 标记）来校准精确的墙面比例。
- **Gemini 2.5 Flash 墙面策展人 Pro**：端侧/云端 AI 布局建议及相框色彩搭配推荐。
- **1:1 打孔 PDF 蓝图导出**：生成可直接粘贴到墙上的可打印全尺寸打孔模板。
- **Play Billing v8 Pro 层及可选 Firebase 云同步**：支持通过 Room 进行本地离线存储，以及通过 Firebase Firestore (`maani-apps`) 进行可选的安全租户同步。

## 双重变体
- `foss`：100% 开源，零分析，零追踪器，零专有 SDK。
- `play`：包含 Google Credential Manager OAuth、Firebase Auth 和 Play Billing 支持。

## 隐私政策
[隐私政策](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hang-craft)

## 许可证
Apache License 2.0 - Copyright 2026 Northfield Software LTD

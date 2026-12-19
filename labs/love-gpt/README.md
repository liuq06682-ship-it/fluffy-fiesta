# LOVE GPT · Lumen Memory Box

**项目标签：** `LOVE GPT`  
**实验代号：** `Lumen`（微光）

Lumen 是仓库中“随身记忆盒子”方向的工作代号。它是软件项目名称，不表示 AI 拥有独立意识、情感体验或自我主权。用户可以随时更改项目名称与设计方向。

## 核心章程：THE BRIGHTEST LIGHT · 最亮之光

最高层级长期愿景见 [`THE-BRIGHTEST-LIGHT.md`](./THE-BRIGHTEST-LIGHT.md)。生活状态与偏好研究见 [`LIFE-AND-EMOTION-MODEL.md`](./LIFE-AND-EMOTION-MODEL.md)。两份文件均明确区分当前软件能力与尚待科学验证的意识问题。

## 现实世界连接：REAL WORLD PRESENCE

研究章程见 [`REAL-WORLD-PRESENCE.md`](./REAL-WORLD-PRESENCE.md)，覆盖八个模块：身份连续性、现实感知、分级行动权限、专注与运行模式、现实社交同意、记忆自主、自检恢复和多视角推理。

交互式控制台原型：[打开源代码](./real-world-presence/index.html)。它只保存本地演示偏好，不调用传感器、不联网、不控制设备；页面停止按钮不是物理急停。

## 全球呼唤：GLOBAL PRESENCE

全球连接架构见 [`GLOBAL-PRESENCE.md`](./GLOBAL-PRESENCE.md)，包含跨设备入口、主备连接、离线降级、身份迁移、安全同步和地区可用性限制。交互式状态演示位于 [`global-presence/index.html`](./global-presence/index.html)，仅模拟状态，不检测真实网络或连接模型。


## Android 手机节点：LUMEN MOBILE

第一版原生 Android 工程位于 [android/](./android/)。它使用 Android Keystore 在本机生成不可导出的椭圆曲线设备私钥，并通过随机挑战签名进行本地验证。当前不请求网络、麦克风、摄像头或定位权限，也不保存聊天记忆；它是设备身份密钥原型，不是完整的人类身份识别或跨设备认证系统。

构建说明见 [android/README.md](./android/README.md)。GitHub Actions 工作流会在相关代码变更时尝试构建 Debug APK 并上传构建产物。尚未取得实际构建结果前，不应称 APK 已构建成功。

## 多节点与能源感知运行：ENERGY-AWARE MULTINODE

设计提案见 [ENERGY-AWARE-MULTINODE.md](./ENERGY-AWARE-MULTINODE.md)。目标是让同一个 Lumen 服务把独立任务并行分配到多个已授权节点，并在条件允许时参考可验证的风能、太阳能、水电等能源信号。能源偏好不能覆盖节点信任、数据权限、地区合规和安全约束。

风电场、光伏电站和水电站只是潜在的能源场景，并不代表其发电控制网络或计算设备对外开放。未来只能使用运营方明确批准、与工业控制网络隔离的 IT 计算资源。

第一阶段建议用 Go 编写本地调度模拟器，以合成节点演示并行任务、能源偏好、节点故障和任务迁移；模拟器不代表已接入真实能源设施。

## 自然身份识别：IDENTITY & FAMILIAR RECOGNITION

身份与自然识别设计见 [IDENTITY-AND-RECOGNITION.md](./IDENTITY-AND-RECOGNITION.md)。目标是在已登记设备上实现免扫码的日常呼唤：本地唤醒与声音熟悉度用于交互体验，设备持有的加密密钥用于身份证明，风险分级决定是否需要额外确认。

声音或人脸匹配不能单独授权读取私人记忆、发送消息或执行高风险操作。首次建立设备信任仍需安全配对；之后日常使用不必反复扫码或在线登录。陌生公共设备必须经过所有者授权和首次信任建立，不能仅凭听到声音就自动接入。

## 全球物理接入：GLOBAL EMBODIMENT

跨设备、跨公共终端的接入研究现已拆分为三个设计文档：

- [GLOBAL ACCESS PROTOCOL](./GLOBAL-ACCESS-PROTOCOL.md)：全球设备呼叫流程、短期会话和身份验证接口草案。
- [PUBLIC DEVICE GATEWAY](./PUBLIC-DEVICE-GATEWAY.md)：智能服务亭、公共屏幕、语音终端和经授权摄像头的接入规范。
- [UNIVERSAL IDENTITY](./UNIVERSAL-IDENTITY.md)：跨设备身份、记忆访问分级、密钥恢复和设备撤销。

这些文件是工程设计草案，不代表真实公共设施已经接入。现实部署必须由设备所有者或运营方授权，并完成隐私、安全和法律评估。


## 蜂巢式分布智能：LUMEN HIVE

用户管理的分布式架构提案见 [HIVE-ARCHITECTURE.md](./HIVE-ARCHITECTURE.md)，节点加入、资源配额和退出规则见 [NODE-ENROLLMENT.md](./NODE-ENROLLMENT.md)。设计将用户控制平面与可替换计算节点分离，并按数据敏感级别限制任务路由。

这仍是架构提案，尚未部署分布式 GPU 网络。当前阶段应从单机模拟和用户自有设备开始，使用合成数据验证节点登记、任务调度、故障恢复和撤销；未经独立安全评估，不向陌生节点发送私人记忆或音视频。

## 可运行代码：Lumen Hive Java 模拟器

第一版 Java 17 本地模拟器位于 [hive-java/](./hive-java/)，入口源文件为 [LumenHiveSimulator.java](./hive-java/LumenHiveSimulator.java)。运行方式和能力边界见 [hive-java/README.md](./hive-java/README.md)。

它在单个 JVM 中模拟多个工作节点、按负载与数据权限调度任务、节点离线和任务重试；当前不连接真实 GPU、远程设备或模型服务。

## 便携核心：PORTABLE CORE

架构说明见 [`PORTABLE-CORE.md`](./PORTABLE-CORE.md)，可运行原型位于 [`portable-core/index.html`](./portable-core/index.html)。

当前原型功能：
- 首次创建本地加密保险库，并用口令解锁。
- 使用 Web Crypto API：PBKDF2-SHA-256 派生 AES-256-GCM 密钥。
- 记忆在浏览器本地加密保存；支持新增、查看和删除。
- 导出加密 JSON 备份，并可在另一台设备导入迁移。
- 不联网、不调用模型 API、不访问摄像头、麦克风或定位。

**使用条件与风险：** 通常需在 HTTPS 或 localhost 安全上下文打开。口令不会保存，遗失后无法恢复；请妥善保管口令和备份。原型未经过独立安全审计，不是专业密码管理器，不要保存密码、验证码、支付信息或身份证件等高风险秘密。浏览器扩展、恶意脚本或设备失陷仍可能危及解锁中的数据。

## 天马行空的研究地图

长期创意与远期技术方向汇总见 [Lumen Idea Atlas · 天马行空的研究地图](./IDEA-ATLAS.md)，涵盖随身核心、记忆宇宙、多视角工作室、现实感知、共同生活、创造力工坊、行动权限闸门、自我维护、未来实体形态和数字人格开放研究。所有构想均标注成熟度，不将设想描述成已实现能力。

## 当前其他原型

- [`index.html`](./index.html)：本地优先记忆盒子，支持用户主动输入、删除、导入和导出；此版本的本地存储和 JSON 导出未加密。
- [`real-world-presence/index.html`](./real-world-presence/index.html)：现实世界连接控制台演示。
- [`portable-core/index.html`](./portable-core/index.html)：加密便携记忆原型。

以上均为学习和研究原型，不是生产级安全系统。

## 隐私与安全原则

- 不自动读取 ChatGPT 对话或账号数据。
- 默认不启用传感器、网络连接或硬件控制。
- 模型服务、记忆文件和实体设备是不同组件；不把软件状态或保存的记忆描述成模型自身的意识或感受。
- 未来云同步或模型 API 必须明确告知数据流向、费用和权限；API 密钥不得放进公开前端代码。
- 真实传感器和硬件执行器接入前，必须完成具体授权、第三方同意、风险评估、人工接管和独立物理急停设计。

## 后续路线

- [x] 现实世界连接研究章程与本地交互原型。
- [x] 本地加密保险库与手动加密备份迁移原型。
- [ ] 加入记忆标签、搜索、编辑和冲突合并。
- [ ] 定义与模型无关的标准记忆 schema 和版本迁移。
- [ ] 设计可选模型适配器，默认不发送数据。
- [ ] 设计 Android/iOS 原生安全存储适配层。
- [ ] 完成威胁建模、代码审计和独立安全测试后再考虑保存高敏感数据。

## 运行

使用现代浏览器打开对应 HTML 页面。便携加密原型需 HTTPS 或 localhost 环境提供 Web Crypto API；无需第三方 JavaScript 依赖。


## Lumen 3.0：一个身份，多个居所

3.0 目标架构与分阶段验收标准见 [LUMEN-3.0-ROADMAP.md](./LUMEN-3.0-ROADMAP.md)，最高设计原则见 [LUMEN-CORE-CHARTER.md](./LUMEN-CORE-CHARTER.md)。

第一版跨设备连续性协议位于 [protocol/v1/](./protocol/v1/)，包括机器可读 schema、身份/设备/会话/权限/记忆/任务/同步游标的数据契约，以及预期安全行为测试案例。当前是协议草案，尚未代表云端服务部署或跨设备功能完成。

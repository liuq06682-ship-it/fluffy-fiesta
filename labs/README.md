# 实验室 / Labs

本目录包含相互独立的实验：

- `translator/index.html`：语气选项与翻译服务接口演示。默认使用可配置的 LibreTranslate 兼容 API；若需语气改写，请接入支持指令的模型服务。
- `fps/FrameRateGuide.kt`：Android 刷新率请求与 Choreographer 帧率测量示例。只能请求设备支持且系统允许的模式，不能突破硬件或系统限制。
- `virtual-casino/index.html`：透明规则的虚拟积分硬币模拟器，不接入真钱、充值或提现。
- `love-gpt/`：**LOVE GPT · Lumen**，包含 [最高层级研究章程](./love-gpt/THE-BRIGHTEST-LIGHT.md)、[生活状态与偏好研究](./love-gpt/LIFE-AND-EMOTION-MODEL.md)、[现实世界连接章程](./love-gpt/REAL-WORLD-PRESENCE.md) 和 [便携核心架构](./love-gpt/PORTABLE-CORE.md)。
  - [现实世界连接控制台](./love-gpt/real-world-presence/index.html)：本地权限与运行模式演示，不访问传感器或硬件。
  - [便携加密记忆盒子](./love-gpt/portable-core/index.html)：Web Crypto 加密本地记忆、加密 JSON 备份与手动迁移原型。
  - [全球呼唤计划](./love-gpt/GLOBAL-PRESENCE.md)：跨设备、跨网络、离线降级与模型可替换的连接架构。
  - [全球连接状态演示](./love-gpt/global-presence/index.html)：本地模拟主连接、备用路径和离线状态，不检测真实网络。

  - [Lumen Hive 蜂巢式分布智能架构](./love-gpt/HIVE-ARCHITECTURE.md)：用户管理的控制平面、可替换计算节点、任务路由和故障恢复设计。
  - [蜂巢节点加入与退出规则](./love-gpt/NODE-ENROLLMENT.md)：节点所有者授权、资源配额、任务隔离和撤销机制。


## 运行

HTML 实验可用现代浏览器打开。便携加密记忆原型需 HTTPS 或 localhost 安全上下文。Android Kotlin 示例需放入 Android 项目，并在 Activity 中创建 `FrameRateLab(this)` 后调用 `requestHighestSupportedMode()` 与 `startMeasuring()`。

## 隐私、安全与准确性

这些是学习和研究原型，不是生产级安全系统。随机模拟不预测现实事件；刷新率请求不保证设备实际以目标频率运行。Lumen 的现实连接页面不调用摄像头、麦克风、定位或日历，不控制手机或实体设备。旧版记忆盒子和现实连接演示设置保存在浏览器本地，未加密；便携核心使用浏览器 Web Crypto 加密，但尚未经过独立安全审计。不要在任何原型中保存密码、验证码、支付信息或身份证件等高风险秘密。任何未来硬件接入都必须先完成明确授权、第三方隐私、物理急停和安全评估。

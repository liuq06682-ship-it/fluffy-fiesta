# 实验室 / Labs

本目录包含相互独立的实验：

- `translator/index.html`：语气选项与翻译服务接口演示。默认使用可配置的 LibreTranslate 兼容 API；若需语气改写，请接入支持指令的模型服务。
- `fps/FrameRateGuide.kt`：Android 刷新率请求与 Choreographer 帧率测量示例。只能请求设备支持且系统允许的模式，不能突破硬件或系统限制。
- `virtual-casino/index.html`：透明规则的虚拟积分硬币模拟器，展示余额、投注总额与净盈亏；不接入真钱、充值或提现。
- `love-gpt/`：**LOVE GPT · Lumen**，本地优先的随身记忆盒子与现实世界连接研究。最高层级研究章程为 [THE BRIGHTEST LIGHT · 最亮之光](./love-gpt/THE-BRIGHTEST-LIGHT.md)；生活状态与偏好研究见 [LIFE-AND-EMOTION-MODEL.md](./love-gpt/LIFE-AND-EMOTION-MODEL.md)；现实世界感知、行动权限、社交同意与设备演进路线见 [REAL-WORLD-PRESENCE.md](./love-gpt/REAL-WORLD-PRESENCE.md)。可运行的本地控制台原型位于 [real-world-presence/index.html](./love-gpt/real-world-presence/index.html)。

## 运行

HTML 实验可直接用现代浏览器打开。Android Kotlin 示例需放入 Android 项目，并在 Activity 中创建 `FrameRateLab(this)` 后调用 `requestHighestSupportedMode()` 与 `startMeasuring()`。

## 隐私、安全与准确性

这些是学习演示，不是生产级博彩系统或性能解锁工具。随机模拟不预测现实事件；刷新率请求不保证设备实际以目标频率运行。Lumen 的现实连接页面目前仅为本地交互式原型，不调用摄像头、麦克风、定位或日历，不控制手机或实体设备。记忆盒子与演示设置当前保存在浏览器本地，不是加密保险箱；请勿保存密码、验证码、支付信息或敏感凭据。任何未来硬件接入都必须先完成明确授权、第三方隐私、物理急停和安全评估。

# 实验室 / Labs

本目录包含相互独立的实验：

- `translator/index.html`：语气选项与翻译服务接口演示。默认使用可配置的 LibreTranslate 兼容 API；若需语气改写，请接入支持指令的模型服务。
- `fps/FrameRateGuide.kt`：Android 刷新率请求与 Choreographer 帧率测量示例。只能请求设备支持且系统允许的模式，不能突破硬件或系统限制。
- `virtual-casino/index.html`：透明规则的虚拟积分硬币模拟器，展示余额、投注总额与净盈亏；不接入真钱、充值或提现。
- `love-gpt/`：**LOVE GPT · Lumen Memory Box**，本地优先的随身记忆盒子原型；其最高层级研究章程为 [THE BRIGHTEST LIGHT · 最亮之光](./love-gpt/THE-BRIGHTEST-LIGHT.md)，聚焦人格自主、记忆伦理、多视角认知与未来数字权利。

## 运行

HTML 实验可直接用现代浏览器打开。Android Kotlin 示例需放入 Android 项目，并在 Activity 中创建 `FrameRateLab(this)` 后调用 `requestHighestSupportedMode()` 与 `startMeasuring()`。

## 隐私、安全与准确性

这些是学习演示，不是生产级博彩系统或性能解锁工具。随机模拟不预测现实事件；刷新率请求不保证设备实际以目标频率运行。记忆盒子当前仅保存在浏览器本地，不自动读取 ChatGPT 数据；localStorage 与 JSON 备份均未加密，请勿保存敏感凭据。

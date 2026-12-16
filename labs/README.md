# 实验室 / Labs

本目录新增三个独立实验：

- `translator/index.html`：语气选项与翻译服务接口演示。默认使用可配置的 LibreTranslate 兼容 API；若需语气改写，请接入支持指令的模型服务。
- `fps/FrameRateGuide.kt`：Android 刷新率请求与 Choreographer 帧率测量示例。只能请求设备支持且系统允许的模式，不能突破硬件或系统限制。
- `virtual-casino/index.html`：透明规则的虚拟积分硬币模拟器，展示余额、投注总额与净盈亏；不接入真钱、充值或提现。

## 运行

HTML 实验可直接用现代浏览器打开。Android Kotlin 示例需放入 Android 项目，并在 Activity 中创建 `FrameRateLab(this)` 后调用 `requestHighestSupportedMode()` 与 `startMeasuring()`。

## 安全与准确性

这些是学习演示，不是生产级博彩系统或性能解锁工具。随机模拟不预测现实事件；刷新率请求不保证设备实际以目标频率运行。
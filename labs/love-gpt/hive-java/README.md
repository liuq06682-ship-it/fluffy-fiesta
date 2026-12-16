# Lumen Hive · Java 本地蜂巢模拟器

这是第一版可运行代码：在**同一个 Java 17 进程**中创建多个虚拟工作节点，按节点能力和数据权限分配任务，并模拟节点离线后的调度变化。

## 运行

在此目录打开终端：

```bash
javac -encoding UTF-8 LumenHiveSimulator.java
java -cp . lumen.hive.LumenHiveSimulator
```

如果编译器提示包路径不匹配，可以从该目录的上一级执行：

```bash
javac -encoding UTF-8 -d out labs/love-gpt/hive-java/LumenHiveSimulator.java
java -cp out lumen.hive.LumenHiveSimulator
```

需要 Java 17 或更新版本。

## 当前实现

- 三个虚拟节点：公共任务节点、可处理脱敏任务节点、可信本地节点。
- 根据节点容量和当前负载选择节点。
- 数据分级：PUBLIC、REDACTED、PRIVATE。
- 节点离线后不再接收任务。
- 任务失败时可尝试其他符合权限要求的节点。
- 显示节点在线状态、任务数量和完成数量。

## 重要边界

- 这是本地模拟器，所有节点都在同一台机器、同一个 JVM 内运行。
- 模拟耗时不代表真实 GPU 推理性能。
- 尚未实现网络通信、真实 GPU 调用、远程节点发现、模型推理或跨设备身份认证。
- PRIVATE 任务只允许 maxDataLevel=2 的可信本地节点处理；不要把真实私人数据放入陌生节点。
- 节点资源只能由设备所有者主动提供，程序不会扫描或占用其他设备。

## 下一阶段

1. 为节点协议添加版本化 JSON 消息。
2. 增加本机 HTTP/WebSocket worker 服务。
3. 让用户自己的第二台设备主动注册为 worker。
4. 加入节点证书、短期令牌、配额和撤销。
5. 在安全审查前只传输合成测试数据。

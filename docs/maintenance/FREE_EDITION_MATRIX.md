# 免费版功能边界

此表只描述独立版构建目标。排除指不进入构建图、Manifest 或 APK，不宣称删掉所有上游历史源文件。

|功能|上游路径/实现|能独立运行 / 外部依赖|独立版处理|状态与证据|
|---|---|---|---|---|
|本地位置|Developer 测试位置提供器|能；需用户系统授权|仅官方模拟位置，保留 mock 标记|DONE，PlaybackService|
|路线、速度、等待、循环|RouteSimulationViewModel + RouteEngine|回放能；地图编辑依赖百度|本地 WGS84 多点回放|DONE，Route / Timeline|
|历史/收藏|SQLite、偏好与 Room|能；旧库需同签名同 ID|旧数据只读，新记录分开保存|DONE，History / FreeApplication|
|搜索、地图、在线导航|百度 SDK / key|否；外部服务|不提供在线服务，以本地输入代替|DONE，MainActivity 编辑器|
|登录、个人信息、同步|AuthManager / RuoYiClient|否；邮箱和服务器|不编入、无假令牌|DONE，独立依赖图|
|订阅、赞助、支付|Sponsor / WebView / Stripe、Paddle、微信、支付宝|否；支付及服务端确认|不编入入口、包查询、网页和轮询|DONE，源码和合并清单|
|配额/弹窗|UsageManager / 订阅检查与消费|否；需服务端|不编入，无假授权|DONE，独立入口|
|统计、更新、FAQ|Firebase、UpdateChecker、在线内容|否；后端|无网络权限，不加载|DONE，合并清单|
|Wi-Fi、基站数据|Wigle/OpenCellID|在线查询需凭据|不接入第三方|SKIPPED|
|步频、相机、Root、Xposed、沙箱|原生与独立组件|不属于公开模拟位置接口|不适配，不构建|SKIPPED|
|NFC|NfcSimulationViewModel|部分本地，需 NFC 硬件或目标应用|未迁移，非位置功能|SKIPPED|

## 交付验收范围

- `77525d0` 与 PR #1 合并 `9fb761e` 的整树一致。根项目只有 `:app`；上游 `app/`、`KailLocationXposed/`、`NewBlackbox/` 与 `7c5116a` 一致。没有独立版必需的配套 APK 或自编译 JNI；两套配套工程未构建、未验证运行时兼容性。不能将参考源码的存在解释为支持这些模式。
- [构建与成品检查](BUILD_AND_TEST.md) 核对合并清单、服务导出和授权、依赖、DEX、assets 及 `.so`。本地功能不加载账号或计费客户端，保留用户授权及系统 mock 标记。单测不替代 Android 运行测试。
- API 33 模拟器记录仅覆盖表内已测场景。真机、其他系统版本、运行时撤权或强杀后的清理、同证书覆盖升级及真实旧库只读兼容仍需验证。不要以卸载旧版作为处理签名冲突的默认方案。

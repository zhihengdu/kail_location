# 旧版定制迁移

`git diff --stat cde0328 8cea53a` 只改以下五个文件。原定制提交为 `8cea53adbc97cea0f47d42791d919f90f6be5507`；A 原样需求、B 重做、C 上游已解决、D 已不存在、E 无关、F 涉及安全/外部授权。没有 C/D 类。状态针对新实现，不代表真机验证。

|编号/类|旧需求与路径（均为 8cea53a）|新版位置及策略|必要性 / 状态 / 验证|
|---|---|---|---|
|C01 A|`.gitignore` 排除签名属性|`.gitignore` 继续忽略并补充证书格式|必要；DONE，核对规则|
|C02 B|`README.md` 记录免费行为及本地签名|双语 README 与 BUILD_AND_TEST 重新按独立工程说明|必要；DONE，双语构建、签名与升级风险和实测结果已对照|
|C03 E/F|`app/src/main/assets/inject.dex` 二进制变动（617984→617536 B）|不引入上游 assets；不能从二进制大小推断语义|无关；SKIPPED，已查二进制 diff|
|C04 F|`app/src/main/cpp/root/fakeloc_common.h` 修改发布身份验证|不迁移，不删除上游完整性检查，不运行该原生组件|不需要；SKIPPED，核对差异|
|C05 B|`app/src/main/java/com/kail/location/auth/UsageManager.kt` 本地功能免登录/免配额|`standalone/` 无商业客户端，入口仅检查平台授权；不返回虚假订阅或账号状态|必要；DONE，核对独立源码、合并清单及依赖树|

旧提交没有改 Manifest、Gradle、配套工程、启动、Compose、登录、支付、数据库或 UI。旧 UI 留有订阅入口。上游 `GoApplication` 初始化 Firebase、账号、次数和地图；`AppDrawer` 通向账号/赞助；`SponsorActivity`、`SponsorScreen`、`CheckoutWebViewActivity` 通过 `RuoYiClient` 访问方案、订单、状态和二维码，含支付跳转而非独立原生支付 SDK。`AuthManager` 保存商业令牌与账户状态，非 Android 权限。位置、路线、导航、独立、基站、Wi-Fi、摄像头与 NFC 共八处 VM 引用用量管理；本地记录不依赖账号。上游商业代码未在 17 个提交中重写。旧逻辑仅修改两个用量函数，不能作为隔离边界，旧原生变更也不适用于新架构。

## 交付时逐项整合

`a4a2a824a2987ff23a3ea5154ee208f7de79ebc5` 在开发端合入旧 `origin/main` 的历史。C01/C02/C03 冲突：保留已涵盖旧忽略规则的扩展列表、独立版签名说明和固定上游资产。C04/C05 虽自动合并，仍会把旧校验及用量修改带回，已分别核对并保留上游原文。独立版继续通过独立构建图提供本地功能，不修改外部授权。`git rev-parse a4a2a82^{tree} bde5ea2^{tree}` 两者均为 `44a838c9216807dba9629f56f7a3030d45a31813`。原五项定制的完整历史仍在旧备份。

[PR #1](https://github.com/zhihengdu/kail_location/pull/1) 合并后，`git diff --exit-code 7c5116a 9fb761e -- app KailLocationXposed NewBlackbox` 为 0，独立版项目和脚本与本地重建时一致。还原旧版本请先只读查看 `backup/pre-sync-20261231-0053`，不要重置或覆盖 main。

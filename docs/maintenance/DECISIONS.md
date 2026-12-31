# 决策日志

- D01 固定上游默认分支 HEAD，不按标签推测应用版本。开发分支不改 main、不开 Release。
- D02 独立版仅使用系统公开授权能力，不移植旧版本的完整性校验变更；非独立模块只记录差异，不构建或分发。
- D03 根 `:app` 直接映射 `standalone/`。不用 Flavor：原 `app/build.gradle.kts` 有跨变体任务、主源码集自动包含商业初始化、原生库和资产，UI/服务/登录相互调用。单独入口与依赖图比逐屏加条件更容易验证。原应用和两个相关工程只留作上游对照，不在根构建图。只复用 `geo`、`views/theme` 两个纯源目录，后续新增文件要审查。只用 Google / Maven Central / 插件门户。无原上报、广告 ID、后端、支付查询、云同步、更新下载器、地图 jar、WebView 收银台、Room/KSP 或 C++ 依赖；不是删除上游文件。
- D04 版本以 APK 配置为准：旧 `1.7.1 (45)`，上游两 APK `1.7.2 (46)`（根 extra 仍为 45，不作应用版本依据），本轮 `1.7.2-free.1 (47)`。保持 namespace 和 Release ID `com.kail.location`，Debug 另加 `.debug` 便于并存；原 `com.kail.locationxposed` 不构建。未找到独立签名材料，不创建新身份，Release 未签名。仅匹配旧独立证书且版本号合规才可能原地升级；不得拿上游签名或卸载覆盖用户数据。
- D05 `HistoryLocation.db` v3 的 WGS84 列、默认偏好 `saved_routes`（BD09）仅只读。新记录单独保存，不升级/删除原库。Room `location_history_db` v2 属在线导航；`HistorySearch.db` 属搜索，不迁移。上游 1→2 迁移列 `is_favorite` 与 entity `isFavorite` 不同，不能假定迁移可靠。签名/ID 不同的安装无权读取旧私有数据。
- D06 没有后端授权需求的功能不加载 AuthManager，不跳过外部服务认证。只支持手动开启的公开系统模拟位置。Debug 与 Release 权限一致，前台服务不可导出，用户显式启动，终止/失去授权时清理，重启不自动恢复模拟。

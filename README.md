# Kail Location Free

[English](README_EN.md) · [构建与测试记录](docs/maintenance/BUILD_AND_TEST.md) · [功能边界](docs/maintenance/FREE_EDITION_MATRIX.md)

这是基于 [Kail Location 上游固定版本](https://github.com/noellegazelle6/kail_location/tree/7c5116a266c5fb1d81c77e8b25a3aaba97717349) 的独立 Android 测试工具，不是上游官方发行版。**仅在有权测试的设备上使用**。使用 Android 公开的模拟位置接口，保留系统 `mock` 标记，可能影响同一设备上的其他应用。

独立版支持定点、多点路线、速度、等待、循环和本地收藏。**不需要账号、订阅或次数额度**，无联网权限，不加载支付、统计、云同步、在线地图或导航。没有 Root、Xposed、沙箱、步频、相机、Wi-Fi、基站或 NFC 模拟。仓库内原应用、配套工程、旧教程和截图仅作上游对照，不代表本版功能。

## 开始测试

1. Android 8.1（API 27）或更高版本。使用自行构建的 Debug APK，或在本 fork 的 **Actions → Free Android** 成功运行中下载 `free-apks-*`，解压后选择 `debug/app-debug.apk`。不要安装未签名的 Release 包。
2. 在“位置与路线”中输入 WGS84 坐标，**纬度在前**，每行 `纬度, 经度[, 等待秒数]`，小数点用 `.`。单行持续定点，多行依次回放。例如：

   ```text
   31.2304, 121.4737, 1
   31.23045, 121.47374, 2
   ```

3. 最多 500 点；等待为 0–86400 整秒，速度为 0.1–100 m/s。循环会在最后一点等待结束后跳回起点；非循环路线到达并完成等待后自动停止。直线插值不做道路匹配，速度和距离是近似值。
4. 编辑、保存不需要授权。播放前按应用提示允许**大致位置**（供定位前台服务使用）和通知，开启系统定位。在系统设置中先启用开发者选项，再在“选择模拟位置信息应用”中选择 **Kail Location Free**。若设置页直接返回，请先检查开发者选项是否启用。回到应用后手动点“开始模拟”。
5. 从应用或通知点“停止”，即可继续编辑。退出测试后可在开发者选项中取消选择。进程被强制终止或权限被撤销时清理可能受限，请检查系统设置，必要时重启测试设备。应用不会在重启后自动开始模拟。

## 记录与升级

- 保存或成功发送首点时写入应用私有历史，最多 100 条；优先保留收藏。载入后可编辑并另存，历史可取消收藏或删除。应用不读取真实轨迹，不将记录发往服务器。
- 仅当同一应用沙盒内已有旧数据时，才会只读显示旧 `HistoryLocation.db` 的 WGS84 位置和 `saved_routes` 中近似转换的 BD-09 路线，各最多 100 条。请在播放前核对转换结果。不会写回旧库、迁移在线导航或登录信息。
- 版本 `1.7.2-free.1`（47）。Debug ID `com.kail.location.debug`，可与原版并装但不能读取原版私有数据。Release ID `com.kail.location`，仅匹配原独立版证书且版本号合规时才可能覆盖升级。**先备份数据，不要为了更换签名卸载旧应用**。不同 CI 运行的 Debug 签名也可能不同。未验证真机或原地升级。

## 从源码构建

在 `develop/free-edition-20261231` 仓库根目录运行。需要 JDK 21、Android SDK 平台 36、Build Tools 36.0.0、命令行工具及 Python 3。设置 `JAVA_HOME`、`ANDROID_HOME`，将 SDK 命令行工具加入 PATH。首次构建需下载依赖；不需要地图密钥、后端、NDK 或发布证书。

```sh
sdkmanager 'platforms;android-36' 'build-tools;36.0.0'
./gradlew --console=plain :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleRelease
python3 scripts/verify_free.py --apk
```

根工程将 `:app` 映射到 `standalone/`，只共享上游 `geo` 和 `views/theme` 源目录。输出：

- `standalone/build/outputs/apk/debug/app-debug.apk`：开发签名，仅供测试。
- `standalone/build/outputs/apk/release/app-release-unsigned.apk`：未签名。发行者如有自己的证书，应在仓库外使用 Android Build Tools `zipalign`、`apksigner sign` 和 `apksigner verify`，不要提交私钥或口令。CI 不签署 Release，也不自动发布。

本 fork 的工作流仅针对上述开发分支。可用 `gh workflow run free-android.yml -R zhihengdu/kail_location --ref develop/free-edition-20261231` 手动触发。详见 [维护入口](docs/maintenance/AGENT_HANDOFF.md) 和 [同步记录](docs/maintenance/UPSTREAM_SYNC.md)。

## 来源与许可证

基于 [noellegazelle6/kail_location](https://github.com/noellegazelle6/kail_location)，感谢原作者、贡献者和[上游列出的参考项目](https://github.com/noellegazelle6/kail_location/blob/7c5116a266c5fb1d81c77e8b25a3aaba97717349/README.md)。独立版改动见 [定制迁移](docs/maintenance/CUSTOM_CHANGES.md) 与 [决策记录](docs/maintenance/DECISIONS.md)。保留 [GNU GPL v3.0](LICENSE.txt)。

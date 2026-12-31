# 构建和测试记录

前期日志原位于临时树内忽略的 `build/maintenance/`，已归档至外部交付目录的 `previous/maintenance/`。本轮最终结果见本文末两节。不要提交私人路径、构建物或密钥。

- 2026-12-31 01:01 UTC `08589ee` IN_PROGRESS：`./gradlew --version` → `build/maintenance/gradle-version.log`。

- 2026-12-31 01:01 UTC `gradle-version` DONE：退出码 0（仅命令执行，验收另记）。

- 2026-12-31 01:01 UTC `08589ee` IN_PROGRESS：`sdkmanager platforms;android-36 build-tools;36.0.0` → `build/maintenance/sdk36.log`。

- 2026-12-31 01:02 UTC `sdk36` DONE：退出码 0（仅命令执行，验收另记）。

## 工具链与基线

- 上游 Wrapper 8.13；根与配套 AGP 8.13.2、Kotlin Android/Compose 2.2.0（`gradlew --version` 中 2.0.21 是 Gradle 内置 Kotlin，不是应用插件）。主/配套 compile/target 36，min 27/29，Java 字节码 11；原 Bcore Java 21、ndk-build 声明 NDK 29.0.13846066；主应用未显式锁 NDK，CMakeLists 要求至少 3.10，不能据旧 README 假定版本。没有构建含注入组件的上游基准或配套工程，状态 SKIPPED，不归类为上游构建失败。
- 本机 macOS arm64，指定 Homebrew OpenJDK 21.0.13.1（系统 java stub 不可用），Gradle 8.13。Android CLI 12.0 有 SDK XML 版本警告；已核对 platform android-36/android.jar 与 Build Tools 36.0.0。独立版同上游主应用 SDK、AGP、Kotlin；无 CMake、NDK、JNI、KSP 需求。`ANDROID_HOME` 指向已安装 SDK，`JAVA_HOME` 指向 JDK 21；不跟踪 local.properties。

- 2026-12-31 01:05 UTC `08589ee` IN_PROGRESS：`./gradlew --console=plain :app:tasks --all` → `build/maintenance/tasks.log`。

- 2026-12-31 01:06 UTC `tasks` DONE：退出码 0（仅命令执行，验收另记）。

S06：任务枚举确认 `assembleDebug`、`testDebugUnitTest`、`lintDebug`、`assembleRelease` 存在。上游 Wrapper JAR 与 8.13 官方版本不同；已换为 Gradle 8.13 发行包中官方 Wrapper（与 gradle/gradle v8.13.0 API blob `9bbc975c742b298b441bfb90dbc124400a3751b9` 及官方 SHA-256 一致），锁定官方 -bin ZIP 的 distributionSha256Sum。仅做工具链检查，未宣称完整 APK 成功。

- 2026-12-31 01:07 UTC `dca671c` IN_PROGRESS：`./gradlew --console=plain :app:dependencies --configuration debugRuntimeClasspath` → `build/maintenance/dependencies.log`。

- 2026-12-31 01:07 UTC `dependencies` FAILED：退出码 1（仅命令执行，验收另记）。

S07 前置修复：使用 8.13 的 JAR 后，原脚本仍用新版 -jar，缺少 Main-Class，dependencies 在 Gradle 之前退出 1。由已校验的 8.13 WrapperMain 生成匹配的两平台脚本再测，不修改业务逻辑。

- 2026-12-31 01:08 UTC `dca671c` IN_PROGRESS：`java -cp gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain wrapper --gradle-version 8.13 --distribution-sha256-sum 20f1b1176237254a6fc204d8434196fa11a4cfb387567519c61556e8710aed78 --network-timeout 60000 --no-validate-url` → `build/maintenance/wrapper.log`。

- 2026-12-31 01:08 UTC `wrapper` FAILED：退出码 1（仅命令执行，验收另记）。

- 2026-12-31 01:17 UTC `dca671c` IN_PROGRESS：`java -cp gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain help --task wrapper` → `build/maintenance/wrapper-help.log`。

- 2026-12-31 01:17 UTC `wrapper-help` DONE：退出码 0（仅命令执行，验收另记）。

- 2026-12-31 01:18 UTC `dca671c` IN_PROGRESS：`java -cp gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain wrapper --gradle-version 8.13 --gradle-distribution-sha256-sum 20f1b1176237254a6fc204d8434196fa11a4cfb387567519c61556e8710aed78 --network-timeout 60000 --no-validate-url` → `build/maintenance/wrapper-813.log`。

- 2026-12-31 01:18 UTC `wrapper-813` DONE：退出码 0（仅命令执行，验收另记）。

- 2026-12-31 01:18 UTC `dca671c` IN_PROGRESS：`./gradlew --console=plain :app:dependencies --configuration debugRuntimeClasspath` → `build/maintenance/deps-813.log`。

- 2026-12-31 01:18 UTC `deps-813` DONE：退出码 0（仅命令执行，验收另记）。

S07 修复结果：`help --task wrapper` 确认参数是 `--gradle-distribution-sha256-sum`。用官方 8.13 JAR 生成配套脚本（bat 保持库内 LF）；生成时跳过 URL 请求，最终配置 `validateDistributionUrl=true`，ZIP 校验值及 JAR blob 未变。两个入口均改用 `org.gradle.wrapper.GradleWrapperMain`，macOS 实测依赖树退出 0 且无 FAILED、原后端/支付/地图或注入模块；Windows 仅静态核对。前两次失败已解决，不再重做 S06。

- 2026-12-31 01:23 UTC `bf5d0eb` IN_PROGRESS：`./gradlew --console=plain :app:compileDebugKotlin` → `build/maintenance/compile-s07.log`。

- 2026-12-31 01:23 UTC `compile-s07` DONE：退出码 0（仅命令执行，验收另记）。

S07 仅编译 Debug Kotlin 和合并清单，退出 0；上游 Theme 和跨版本 Criteria 有弃用警告。清单为五项系统权限和 AndroidX 自有签名权限，无 INTERNET、后台或精确定位；自有服务不导出，AndroidX ProfileInstallReceiver 受 DUMP 保护。尚未运行应用。

- 2026-12-31 01:24 UTC `adab548` IN_PROGRESS：`./gradlew --console=plain :app:testDebugUnitTest` → `build/maintenance/unit-s08.log`。

- 2026-12-31 01:24 UTC `unit-s08` DONE：退出码 0（仅命令执行，验收另记）。

- 2026-12-31 01:25 UTC `adab548` IN_PROGRESS：`python3 scripts/verify_free.py` → `build/maintenance/source-s08.log`。

- 2026-12-31 01:25 UTC `source-s08` DONE：退出码 0（仅命令执行，验收另记）。

S08：JUnit XML 7 + 5 = 12 例，失败/错误/跳过均为 0，覆盖输入及上下限、等待、速度、跨日期变更线、重复点与循环、写盘重开、收藏删除与容量、坏文件保护、旧路线异常及转换。JVM 仅用测试依赖 org.json，旧 SQLite 与系统服务不在此范围。`scripts/verify_free.py` 核对源码权限、两处共享目录文件集、敏感依赖及组件；代码审查确认无自动启动、导出服务或写旧库路径。`--apk` 在 S09 核对成品。

- 2026-12-31 01:26 UTC `88f922c` IN_PROGRESS：`./gradlew --console=plain :app:assembleDebug` → `build/maintenance/debug-s09.log`。

- 2026-12-31 01:26 UTC `debug-s09` DONE：退出码 0（仅命令执行，验收另记）。

- 2026-12-31 01:26 UTC `88f922c` IN_PROGRESS：`./gradlew --console=plain :app:lintDebug` → `build/maintenance/lint-s09.log`。

- 2026-12-31 01:27 UTC `lint-s09` FAILED：退出码 1（仅命令执行，验收另记）。

- 2026-12-31 01:27 UTC `88f922c` IN_PROGRESS：`./gradlew --console=plain :app:assembleRelease` → `build/maintenance/release-s09.log`。

- 2026-12-31 01:28 UTC `release-s09` DONE：退出码 0（仅命令执行，验收另记）。

- 2026-12-31 01:29 UTC `88f922c` IN_PROGRESS：`./gradlew --console=plain :app:lintDebug :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease` → `build/maintenance/all-s09.log`。

- 2026-12-31 01:30 UTC `all-s09` DONE：退出码 0（仅命令执行，验收另记）。

- 2026-12-31 01:30 UTC `88f922c` IN_PROGRESS：`python3 scripts/verify_free.py --apk` → `build/maintenance/verify-s09.log`。

- 2026-12-31 01:30 UTC `verify-s09` FAILED：退出码 1（仅命令执行，验收另记）。

- 2026-12-31 01:31 UTC `88f922c` IN_PROGRESS：`python3 scripts/verify_free.py --apk` → `build/maintenance/verify-type-s09.log`。

- 2026-12-31 01:31 UTC `verify-type-s09` DONE：退出码 0（仅命令执行，验收另记）。

S09：首轮 Debug/Release 0，Lint 1（两处 WrongConstant），按 SDK 36 要求使用 ProviderProperties，复核 SDK 27 对应 Criteria 值一致。`all-s09` 四项退出 0（100 tasks executed），12 例通过；Lint 0 错、20 警告、2 提示（工具/依赖更新、上游命名、旧 SDK 常量内联及备份属性）。AndroidX graphics path 无本地 NDK 可剥离符号，按原包纳入。初次成品脚本只接受 `location`，`apkanalyzer` 输出 `0x8`，已用 SDK `ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION = 8` 核对并修正检查；`verify-type-s09` 为 0。

两 APK 版本 1.7.2-free.1 (47)，min 27 / target 36，权限及导出组件符合预期，原生库仅 AndroidX graphics path，Release assets 仅 dexopt 基线，无原注入资产；DEX 包名扫描未发现上游业务/支付/地图。`apksigner verify` Debug 通过，Release 预期未签名（Missing META-INF/MANIFEST.MF），不可直接安装。此轮本机产物（不同机器/签名的 SHA 可不同）：

|路径（相对 standalone/build/outputs/apk/）|字节|SHA-256|
|---|---:|---|
|debug/app-debug.apk|9554053|`933906ff674674c05bcdb82bc0b03c42d85c33c1d6b2ca66b0e20c061dfcb61f`|
|release/app-release-unsigned.apk|7023161|`6bdce6be4cbfe7c36860efb9933e6a0f3a2b3207503edb2e14478ef7c1d41df5`|

- 2026-12-31 01:31 UTC `4a6e737` IN_PROGRESS：`avdmanager create avd -n kailFree33 -k system-images;android-33;google_apis;arm64-v8a -d pixel_5` → `build/maintenance/avd-s10.log`。

- 2026-12-31 01:31 UTC `avd-s10` DONE：退出码 0（仅命令执行，验收另记）。
- S10 临时 AVD：独立 ANDROID_AVD_HOME，`emulator -avd kailFree33 -port 5586 -no-window -no-audio -no-snapshot -no-boot-anim -gpu swiftshader_indirect`，日志 `build/maintenance/emulator-s10.log`；只对该序列号做 UI 测试。

- 2026-12-31 01:32 UTC `4a6e737` IN_PROGRESS：`adb -s emulator-5586 install standalone/build/outputs/apk/debug/app-debug.apk` → `build/maintenance/install-s10.log`。

- 2026-12-31 01:32 UTC `install-s10` DONE：退出码 0（仅命令执行，验收另记）。

## S10 设备检查（2026-12-31 UTC）

仅新建 Android 13 (API 33) Google APIs arm64 模拟器，Debug 冷安装，`am start -W` 成功。按下列路径用 `uiautomator dump` / `input`、`dumpsys activity services` / `location` 核对，忽略目录内 `ui-s10.log` 保留测试记录。系统“关于设备”页不断刷新导致一次 dump 无法空闲，改用截图定位系统选项。应用测试断言退出 0，crash buffer 为空，模拟器关闭退出 0，临时 AVD 已删除。

1. 未授权时空输入报错；填示例、保存、收藏、载入正常。通过系统弹窗选“仅使用时的大致位置”和通知。未启用开发者选项时系统设置可能直接返回，先在系统设置开启，再选本应用，回到前台才显示开始按钮。
2. 两点路线播放时服务 `isForeground=true`，GPS 带 `mock` 标记，速度 1.4 m/s，坐标更新；到达终点后自动停止。重新启用循环，超过一周期仍回放，点停止后可编辑；两次均查到 `removed mock provider override`。
3. 在新建 Debug 沙盒放入**合成** HistoryLocation.db v3 和 saved_routes，冷启动看到收藏和旧位置、旧路线（BD-09 39.915,116.404 → 约 39.90725,116.39138），旧记录仅有载入操作。载入单点，系统显示 mock、速度 0；切到桌面后用通知停止，覆盖已移除。编辑名称另存、确认删除该副本，重启仅保留预期三条、服务未重启；旧数据库和偏好 SHA-256 均未变。
4. 未验证真机、其他 Android 版本、强杀/运行时撤权、真实旧版签名升级或真实旧库；这些不是本次模拟器通过项。无 Release 签名或上游模块测试。

- 2026-12-31 01:48 UTC `5472158` IN_PROGRESS：`actionlint .github/workflows/free-android.yml` → `build/maintenance/workflow-s11.log`。

- 2026-12-31 01:48 UTC `workflow-s11` DONE：退出码 0（仅命令执行，验收另记）。

- 2026-12-31 01:54 UTC `d6cab8a` IN_PROGRESS：`gh workflow run free-android.yml -R zhihengdu/kail_location --ref develop/free-edition-20261231` → `build/maintenance/manual-s11.log`。

- 2026-12-31 01:54 UTC `manual-s11` DONE：退出码 0（仅命令执行，验收另记）。

## S11 GitHub Actions

`actionlint` 0。首推 `d6cab8a` 退出 0，GitHub [push 52881634810](https://github.com/zhihengdu/kail_location/actions/runs/52881634810) 成功，`gh run watch --exit-status` 0，含 SDK 安装、单测、Lint、Debug 和 Release、成品脚本。下载核对 artifact `18295637601`（free-apks-1，保留 7 天）ZIP SHA-256 与 API 摘要 `ce74cacf48dd9efe7089bf8e04547fe0ba02300dc57e7221df013bfa268eebd0` 一致；归档仅 `debug/app-debug.apk` 与 `release/app-release-unsigned.apk`，非 Release。另用 gh 指定开发分支手动触发 [workflow_dispatch 52882218630](https://github.com/zhihengdu/kail_location/actions/runs/52882218630)，CLI 退出 0，`build/maintenance/ci-manual-watch.log` 跟踪运行结果。

- 2026-12-31 01:58 UTC `d6cab8a` IN_PROGRESS：`python3 build/maintenance/check-docs.py` → `build/maintenance/docs-s12.log`。

- 2026-12-31 01:58 UTC `docs-s12` DONE：退出码 0（仅命令执行，验收另记）。

`52882218630` 已核对事件 `workflow_dispatch`、分支和 SHA，结论 success，watch 退出 0；无需修改默认分支。S12 本地复核 11 份文档相对链接、两份 README 中的任务、输出路径、版本和固定点，退出 0。本地日志包装脚本仅用来记录此次过程，不作为构建前提。


## 最终交付复验（2026-12-31 UTC）

构建基线：`a4a2a82`（整合旧历史的树与 `bde5ea2` 相同），独立版工程和脚本不变。外部交付目录 `~/kail_location-delivery-20261231/`，旧结果在 `previous/`，本轮每条命令写 `logs/<名称>.log` 与 `exits.tsv`，不提交本地文件。使用上文工具链。先 `./gradlew --version` 和 `./gradlew --console=plain projects :app:tasks --all` 确认真实构建图；分别用 `./gradlew --console=plain` 执行 `:app:clean`、`:app:assembleDebug`、`:app:testDebugUnitTest`、`:app:lintDebug`、`:app:assembleRelease` 和 `:app:dependencies --configuration releaseRuntimeClasspath`，最后 `python3 scripts/verify_free.py --apk`。以实际任务、JUnit XML、Lint 报告和两个 APK 的检查结果验收。

|命令（Gradle 任务均从根目录单独执行）|日志名|退出码及验收|
|---|---|---|
|`actionlint .github/workflows/free-android.yml`、`python3 scripts/verify_free.py`|actionlint、source|0、0|
|`./gradlew --version`、`projects :app:tasks --all`|version、tasks|0、0；Gradle 8.13、JDK 21.0.13.1；仅 `:app`|
|`:app:clean`、`:app:assembleDebug`|clean、assembleDebug|0、0|
|`:app:testDebugUnitTest`|testDebugUnitTest|0；HistoryTest 5、RouteTest 7，无失败、错误或跳过|
|`:app:lintDebug`|lintDebug|0；0 错误、19 警告、2 提示；依赖版本、内联常量、命名和备份属性|
|`:app:assembleRelease`|assembleRelease|0；含 lintVitalRelease|
|`:app:dependencies --configuration releaseRuntimeClasspath`|deps|0；未见未解析依赖或上游商业/配套模块|
|`python3 scripts/verify_free.py --apk`、本机文档检查|verify-apk、docs|0、0|
|`apksigner verify --verbose`（Debug 额外 `--print-certs`）|debug-signature、release-unsigned-check|Debug 0；Release **1**，预期缺少签名 `Missing META-INF/MANIFEST.MF`，不是构建失败|

两个 APK 的字节数和 SHA-256 与 S09 表逐字一致。已检查 `aapt dump badging`、ZIP 完整性、成品清单和 DEX；无 INTERNET、无额外业务 JNI，仅有 AndroidX graphics path。最终交付目录的 `apk/` 按相同 `debug/`、`release/` 结构归档，`shasum -a 256 -c SHA256SUMS` 可复核。本次 `adb devices` 无设备，S10 是此前同一 APK 的模拟器记录，不是本轮真机结果。未安装 SDK NDK/CMake，独立版不要求它们；Xposed 是独立工程、NewBlackbox 是原应用模块，均不在该版项目图，**仅核对隔离和源文件一致性，未构建或做兼容性承诺**。

## 最终 GitHub Actions 与归档

仓库 `zhihengdu/kail_location`，工作流 Free Android (`475110976`)。逐个核对 head SHA、事件、分支、build job 以及测试/Lint/双 APK、成品检查、上传步骤，不以只有工作流名称或已跳过任务视为通过。

|事件|对应提交|结果与 `gh run watch --exit-status` 退出码|
|---|---|---|
|[开发 push 52886344107](https://github.com/zhihengdu/kail_location/actions/runs/52886344107)|`77525d0`|success，0|
|[开发 workflow_dispatch 52886353655](https://github.com/zhihengdu/kail_location/actions/runs/52886353655)|`77525d0`|success，0|
|[PR #1 pull_request 52886989469](https://github.com/zhihengdu/kail_location/actions/runs/52886989469)|head `77525d0`，合成树等于开发树|success，0|
|[main push 52887728539](https://github.com/zhihengdu/kail_location/actions/runs/52887728539)|`9fb761e`|success，0|

开发 push、`gh workflow run`、创建 PR、`gh pr merge --merge --match-head-commit`、本地快进均退出 0。`main` 构建 artifact `18296774775` 下载核对退出 0，ZIP 16,577,522 字节，SHA-256 `8af67616bdc012bc74d922a7a79879fba7011503bf842dedc64e4315c13e0228` 与 API 一致；仅两个预期 APK。CI 归档保留期 7 天，本地留存 `checks/free-apks-52887728539.zip`。CI 和本机产物摘要可能不同，不能混用 Debug 证书。最终文档另触发一次 main 构建，精确 SHA 和运行结果按 [交付状态](TASK_STATE.md) 查询。

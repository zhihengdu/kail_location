# 构建和测试记录

日志按阶段存放在工作树内忽略的 `build/maintenance/`，不要提交本地路径和私钥。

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

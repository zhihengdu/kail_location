# 构建和测试记录

尚未运行。日志按阶段存放在工作树内忽略的 `build/maintenance/`，不要提交本地路径和私钥。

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

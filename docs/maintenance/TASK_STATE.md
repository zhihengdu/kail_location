# 交付状态与恢复 · 2026-12-31 UTC

**新版已合入 fork 的 `main`，合并提交的本地文件树和 GitHub Actions 均已核实。** 不再执行 S13、重开 PR 或再次合并。后续仅涉及交付文档本身的 CI 和本机清理；最终 SHA、运行 ID 和清理实测以 [PR #1](https://github.com/zhihengdu/kail_location/pull/1) 交付记录及下方核验方法为准。

|对象|已核实的值|
|---|---|
|原版与本地/远程 `backup/pre-sync-20261231-0053`|`8cea53adbc97cea0f47d42791d919f90f6be5507`（合并后已再次核对）|
|上游固定点|`7c5116a266c5fb1d81c77e8b25a3aaba97717349`|
|开发分支 `develop/free-edition-20261231`|`77525d07027299e108566e104a866561dca05ee9`|
|PR #1 合并提交（代码交付点）|`9fb761efac878d4723a013414ee84d8231bb8f30`，2026-12-31 02:37:49 UTC，两个父提交分别为旧 main、开发头|
|开发、预合并、正式合并共用树|`0ea61b516d1f13baebbb70ab9e44d739cca30a33`|

## 交付检查点

- **FINAL_CHECK**：S01–S13 已完成。开发首轮 `bde5ea2` 的 [push 52882740640](https://github.com/zhihengdu/kail_location/actions/runs/52882740640) 成功。旧端 1 / 开发端 27 个提交，三个冲突和两个自动合并文件均逐项审查，详见 [定制清单](CUSTOM_CHANGES.md)。
- **LOCAL_BUILD**：干净构建、单测 12/12、Lint、Debug、未签名 Release 和成品校验通过，已归档。退出码及真机限制见 [构建记录](BUILD_AND_TEST.md)。
- **CI_BUILD**：开发头正常推送，push `52886344107`、手动 `52886353655` 均 success。
- **PR_PREPARE**：不存在重复 PR；同仓 `zhihengdu/kail_location` 的 `main` ← `develop/free-edition-20261231`，预合并树与开发头相同。
- **PR_MERGE**：PR 构建 `52886989469` 成功，所有检查通过，匹配开发头 SHA 后采用 Merge Commit，未自动删分支。
- **MAIN_VERIFY**：`9fb761e` 对应 [main push 52887728539](https://github.com/zhihengdu/kail_location/actions/runs/52887728539) success，产物 ZIP 已核对。原工作区干净，`git pull --ff-only origin main` 退出 0；本地与远程代码树一致。未创建 Release 或标签。

## 末次提交和清理的核对方法

文档提交无法在自身内容里写入自己的 SHA、之后的 CI 结果或本地删除结果。**交付后的实测终态见 [PR #1 交付记录](https://github.com/zhihengdu/kail_location/pull/1) 与原仓库 `$(git rev-parse --git-common-dir)/TASK_STATE.md`**，副本在 `~/kail_location-delivery-20261231/TASK_STATE.md`。若记录缺失，按下面的事实恢复，不重开 PR，不追写循环触发构建的状态提交。

```sh
git remote -v
git worktree list --porcelain
git status --short --branch
git branch -avv
git ls-remote --heads origin main 'backup/*' develop/free-edition-20261231
gh pr view 1 --repo zhihengdu/kail_location --json state,mergeCommit,headRefOid,url
# 确认 origin 正确后 fetch；定位本轮最后一个文档提交，不能把后续新提交当作本轮 CI。
git fetch origin
final=$(git log -1 --format=%H --fixed-strings --grep='docs: finalize free edition delivery for PR #1' origin/main)
test -n "$final" && gh run list --repo zhihengdu/kail_location --branch main --event push --commit "$final" --json databaseId,headSha,status,conclusion,url
```

|阶段|验收与断点恢复|
|---|---|
|DOCS_FINALIZE|文档提交父为 `9fb761e`，仅改 `docs/maintenance/`；按上面的 SHA 验证 Free Android 的实际 build、单测/Lint、成品检查与上传成功。未成功时保留开发环境。|
|WORKTREE_CLEANUP|在原仓库核实备份、产物/日志及无在途构建，临时树干净、无私人配置或未推送提交后才 `git worktree remove`、`git worktree prune`。核对注册与目录均消失，原仓库完整。|
|BRANCH_CLEANUP|仅当开发头 `77525d0` 是 `origin/main` 祖先，且待删除分支仍指向同一 SHA 时，先 `git branch -d` 再删除 origin 同名开发引用。引用已不存在则不重建；指向其他提交则保留。|
|COMPLETED|原工作树可用；本地、远程 main 一致；交付记录、最终 CI、产物校验和与远程备份 SHA 均已核实。旧备份、历史标签和 Release 保留。|

## 历史开发日志（UTC；以下待办不再表示当前进度）

- S01–S03：原 main 无工作区/暂存/未跟踪文件、无 stash、无分离 HEAD 或进行中操作，备份已核对。两边均无 AGENTS.md，开发工作树新建入口。S04 之前无开发分支，以上步骤在首个检查点回填。

- 2026-12-31 00:57 UTC `e2e1b59` → IN_PROGRESS S05：S04 入口和八份文档已提交，父提交为 7c5116a。开始核对旧修改、商业链、数据库和项目边界。

- 2026-12-31 01:00 UTC `e2e1b59` → IN_PROGRESS S06：S05 已将五项定制、17 提交、工程和商业链写入 UPSTREAM_SYNC、CUSTOM_CHANGES、FREE_EDITION_MATRIX。S06 核对环境与工具，随后单独隔离目标。

- 2026-12-31 01:01 UTC `08589ee` IN_PROGRESS：`./gradlew --version`，日志 `build/maintenance/gradle-version.log`（工作树差异见 git status）。

- 2026-12-31 01:01 UTC `gradle-version` DONE：退出码 0（仅命令执行，验收另记）。

- 2026-12-31 01:01 UTC `08589ee` IN_PROGRESS：`sdkmanager platforms;android-36 build-tools;36.0.0`，日志 `build/maintenance/sdk36.log`（工作树差异见 git status）。

- 2026-12-31 01:02 UTC `sdk36` DONE：退出码 0（仅命令执行，验收另记）。

- 2026-12-31 01:05 UTC `08589ee` IN_PROGRESS：`./gradlew --console=plain :app:tasks --all`，日志 `build/maintenance/tasks.log`（工作树差异见 git status）。

- 2026-12-31 01:06 UTC `tasks` DONE：退出码 0（仅命令执行，验收另记）。

- 2026-12-31 01:07 UTC `08589ee` → IN_PROGRESS S07：S06 配置根 Gradle、Wrapper、standalone 构建脚本与 Manifest，记录 D03–D06。S07 实现编辑、旧记录只读兼容、授权与服务生命周期。

- 2026-12-31 01:07 UTC `dca671c` IN_PROGRESS：`./gradlew --console=plain :app:dependencies --configuration debugRuntimeClasspath`，日志 `build/maintenance/dependencies.log`（工作树差异见 git status）。

- 2026-12-31 01:07 UTC `dependencies` FAILED：退出码 1（仅命令执行，验收另记）。

- 2026-12-31 01:08 UTC `dca671c` IN_PROGRESS：`java -cp gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain wrapper --gradle-version 8.13 --distribution-sha256-sum 20f1b1176237254a6fc204d8434196fa11a4cfb387567519c61556e8710aed78 --network-timeout 60000 --no-validate-url`，日志 `build/maintenance/wrapper.log`（工作树差异见 git status）。

- 2026-12-31 01:08 UTC `wrapper` FAILED：退出码 1（仅命令执行，验收另记）。

- 2026-12-31 01:17 UTC `dca671c` → IN_PROGRESS S07：复核两工作树、日志、提交及 CI；先修复脚本与官方 JAR 不匹配和参数错误，再核对依赖与实现 S07。

- 2026-12-31 01:17 UTC `dca671c` IN_PROGRESS：`java -cp gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain help --task wrapper`，日志 `build/maintenance/wrapper-help.log`（工作树差异见 git status）。

- 2026-12-31 01:17 UTC `wrapper-help` DONE：退出码 0（仅命令执行，验收另记）。

- 2026-12-31 01:18 UTC `dca671c` IN_PROGRESS：`java -cp gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain wrapper --gradle-version 8.13 --gradle-distribution-sha256-sum 20f1b1176237254a6fc204d8434196fa11a4cfb387567519c61556e8710aed78 --network-timeout 60000 --no-validate-url`，日志 `build/maintenance/wrapper-813.log`（工作树差异见 git status）。

- 2026-12-31 01:18 UTC `wrapper-813` DONE：退出码 0（仅命令执行，验收另记）。

- 2026-12-31 01:18 UTC `dca671c` IN_PROGRESS：`./gradlew --console=plain :app:dependencies --configuration debugRuntimeClasspath`，日志 `build/maintenance/deps-813.log`（工作树差异见 git status）。

- 2026-12-31 01:18 UTC `deps-813` DONE：退出码 0（仅命令执行，验收另记）。

- 2026-12-31 01:19 UTC `dca671c` → IN_PROGRESS S07：两项 FAILED 已查明并修复；继续实现本地业务，沿用 S06 隔离边界。

- 2026-12-31 01:23 UTC `bf5d0eb` IN_PROGRESS：`./gradlew --console=plain :app:compileDebugKotlin`，日志 `build/maintenance/compile-s07.log`（工作树差异见 git status）。

- 2026-12-31 01:23 UTC `compile-s07` DONE：退出码 0（仅命令执行，验收另记）。

- 2026-12-31 01:24 UTC `bf5d0eb` → IN_PROGRESS S08：S07 完成双语编辑、公开 GPS 测试提供器前台回放、独立历史和旧数据只读兼容；S08 增加离线逻辑、文件及构建边界回归。

- 2026-12-31 01:24 UTC `adab548` IN_PROGRESS：`./gradlew --console=plain :app:testDebugUnitTest`，日志 `build/maintenance/unit-s08.log`（工作树差异见 git status）。

- 2026-12-31 01:24 UTC `unit-s08` DONE：退出码 0（仅命令执行，验收另记）。

- 2026-12-31 01:25 UTC `adab548` IN_PROGRESS：`python3 scripts/verify_free.py`，日志 `build/maintenance/source-s08.log`（工作树差异见 git status）。

- 2026-12-31 01:25 UTC `source-s08` DONE：退出码 0（仅命令执行，验收另记）。

- 2026-12-31 01:26 UTC `adab548` → IN_PROGRESS S09：S08 完成。S09 依次确认 Debug、单测（S08 同一源码）、Lint、Release 及双 APK 清单/DEX/签名，记录实际结果。

- 2026-12-31 01:26 UTC `88f922c` IN_PROGRESS：`./gradlew --console=plain :app:assembleDebug`，日志 `build/maintenance/debug-s09.log`（工作树差异见 git status）。

- 2026-12-31 01:26 UTC `debug-s09` DONE：退出码 0（仅命令执行，验收另记）。

- 2026-12-31 01:26 UTC `88f922c` IN_PROGRESS：`./gradlew --console=plain :app:lintDebug`，日志 `build/maintenance/lint-s09.log`（工作树差异见 git status）。

- 2026-12-31 01:27 UTC `lint-s09` FAILED：退出码 1（仅命令执行，验收另记）。

- 2026-12-31 01:27 UTC `88f922c` IN_PROGRESS：`./gradlew --console=plain :app:assembleRelease`，日志 `build/maintenance/release-s09.log`（工作树差异见 git status）。

- 2026-12-31 01:28 UTC `release-s09` DONE：退出码 0（仅命令执行，验收另记）。

- 2026-12-31 01:29 UTC `88f922c` → IN_PROGRESS S09：SDK 36 对 addTestProvider 要求 ProviderProperties 常量；javap 对比 SDK 27 Criteria 两个值均为 1。改用可编译内联的公开常量，不禁用检查。同时补 Android 12+ 数据迁移排除规则。

- 2026-12-31 01:29 UTC `88f922c` IN_PROGRESS：`./gradlew --console=plain :app:lintDebug :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease`，日志 `build/maintenance/all-s09.log`（工作树差异见 git status）。

- 2026-12-31 01:30 UTC `all-s09` DONE：退出码 0（仅命令执行，验收另记）。

- 2026-12-31 01:30 UTC `88f922c` IN_PROGRESS：`python3 scripts/verify_free.py --apk`，日志 `build/maintenance/verify-s09.log`（工作树差异见 git status）。

- 2026-12-31 01:30 UTC `verify-s09` FAILED：退出码 1（仅命令执行，验收另记）。

- 2026-12-31 01:31 UTC `88f922c` IN_PROGRESS：`python3 scripts/verify_free.py --apk`，日志 `build/maintenance/verify-type-s09.log`（工作树差异见 git status）。

- 2026-12-31 01:31 UTC `verify-type-s09` DONE：退出码 0（仅命令执行，验收另记）。

- 2026-12-31 01:31 UTC `88f922c` → IN_PROGRESS S10：S09 两次失败已解决。S10 使用隔离的临时 API 33 AVD，仅操作测试实例，检查 Debug 安装、系统授权、定点/路线、停止和重开。

- 2026-12-31 01:31 UTC `4a6e737` IN_PROGRESS：`avdmanager create avd -n kailFree33 -k system-images;android-33;google_apis;arm64-v8a -d pixel_5`，日志 `build/maintenance/avd-s10.log`（工作树差异见 git status）。

- 2026-12-31 01:31 UTC `avd-s10` DONE：退出码 0（仅命令执行，验收另记）。

- 2026-12-31 01:32 UTC `4a6e737` IN_PROGRESS：`adb -s emulator-5586 install standalone/build/outputs/apk/debug/app-debug.apk`，日志 `build/maintenance/install-s10.log`（工作树差异见 git status）。

- 2026-12-31 01:32 UTC `install-s10` DONE：退出码 0（仅命令执行，验收另记）。
- S10：通过 adb 验证独立模拟器 UI（am start -W、uiautomator dump / input、dumpsys location/services），仅使用测试坐标和系统弹窗/开发者选项；过程日志 `build/maintenance/ui-s10.log`。

- 2026-12-31 01:48 UTC `4a6e737` → IN_PROGRESS S11：S10 完成，含系统界面授权、定点和循环、通知停止、合成旧数据只读及冷启动。S11 仅为开发分支建 APK 工作流，actionlint 后普通推送验证 GitHub 运行和手动入口；不改默认分支。

- 2026-12-31 01:48 UTC `5472158` IN_PROGRESS：`actionlint .github/workflows/free-android.yml`，日志 `build/maintenance/workflow-s11.log`（工作树差异见 git status）。

- 2026-12-31 01:48 UTC `workflow-s11` DONE：退出码 0（仅命令执行，验收另记）。

- S11：actionlint 退出 0；GitHub Actions 已启用，默认分支 main 没有工作流。计划仅 `git push -u origin HEAD:refs/heads/develop/free-edition-20261231`，在 `build/maintenance/push-s11.log` 记输出，用 gh 跟踪实际运行，不推标签。
- S11 首推 d6cab8a 退出 0，2026-12-31 UTC GitHub push run 52881634810 已启动，跟踪日志 `build/maintenance/ci-watch-s11.log`。

- 2026-12-31 01:54 UTC `d6cab8a` IN_PROGRESS：`gh workflow run free-android.yml -R zhihengdu/kail_location --ref develop/free-edition-20261231`，日志 `build/maintenance/manual-s11.log`（工作树差异见 git status）。

- 2026-12-31 01:54 UTC `manual-s11` DONE：退出码 0（仅命令执行，验收另记）。

- 2026-12-31 01:56 UTC `d6cab8a` → IN_PROGRESS S12：GitHub 已确认首推、权限和产物；手动触发返回 run 52882218630。S12 编写双语说明、升级风险、下轮同步及 main 对比，发版/合并不在授权范围。

- 2026-12-31 01:58 UTC `d6cab8a` IN_PROGRESS：`python3 build/maintenance/check-docs.py`，日志 `build/maintenance/docs-s12.log`（工作树差异见 git status）。

- 2026-12-31 01:58 UTC `docs-s12` DONE：退出码 0（仅命令执行，验收另记）。

- 2026-12-31 01:58 UTC `d6cab8a` → IN_PROGRESS S13：S12 双语说明、签名及兼容风险、下轮同步与 main 分叉审查完成。S13 仅普通快进推送开发分支，核对三分支 SHA、Actions 和两个工作树；维护收尾提交仅更新事实，不触发重复构建。

- S13 待执行：`git -c push.followTags=false push origin HEAD:refs/heads/develop/free-edition-20261231`；日志 `build/maintenance/push-s13.log`，`gh run list` 和 `gh run watch --exit-status` 复核本次 README 推送的运行，日志 `build/maintenance/ci-final-watch.log`。
- S13 复核完成：`push-s13.log`、`remote-s13.log`、`ci-final-watch.log` 和远端 `bde5ea2` 对应 [52882740640](https://github.com/zhihengdu/kail_location/actions/runs/52882740640) 的记录一致。后续最终交付见本页开头。

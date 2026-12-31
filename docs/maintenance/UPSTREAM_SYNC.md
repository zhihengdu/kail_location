# 本轮 Git 事实（2026-12-31 UTC）

|对象|分支 / 位置|SHA|
|---|---|---|
|本地与 origin 默认分支|main|`8cea53adbc97cea0f47d42791d919f90f6be5507`|
|本地与远端备份|backup/pre-sync-20261231-0053|`8cea53adbc97cea0f47d42791d919f90f6be5507`|
|共同祖先|merge-base|`cde0328428e004471a273080bb8d0baff19a44e3`|
|upstream 默认分支|main（v1.7.6）|`7c5116a266c5fb1d81c77e8b25a3aaba97717349`|

origin 为 zhihengdu/kail_location，upstream 为 noellegazelle6/kail_location。先检查原仓库 304 个提交和工作树，历史路径与常见私钥/token 模式检查未发现私钥文件；已有上游 `app/google-services.json` 客户端配置，非本次新增，不用于独立版。此检查非完整安全审计。原工作区、索引及未跟踪均空，main 与远端相同，无须快照。备份只为 origin 现有提交新增引用；第一次 zsh refspec 展开错误未推送，修正后 `git ls-remote` 验证一致。`git fetch origin`、`git fetch upstream --tags`、`git ls-remote --symref ... HEAD` 和 `git remote set-head ... -a` 验证默认分支；`git rev-list --left-right --count` 为 1 / 17。新工作树直接从上游 SHA 开分支，不合并旧 main。

## 完整增量（祖先 → 两端）

旧端唯一 `8cea53a`（5 文件 +45/−94），详见 [定制清单](CUSTOM_CHANGES.md)。上游端 17 个提交，净 107 文件 +3985/−4114。`git log --left-right --cherry-pick` 未消去任何提交。以下按时间顺序，数字为单提交文件数，不等同净文件数。

|提交|文件|核对内容|
|---|---:|---|
|ee2c332|13|基站、独立模拟、Wi-Fi 选择 UI 和多语言提示|
|b63031f|3|原生启动及 Root 部署层调整|
|ee8cf87|27|双语说明、操作教程与原生代码调整|
|d952077|4|Root 模式及应用隐藏相关变动|
|2cc92ae|60|通信层替换、设置精简、Wi-Fi / 基站状态与界面、Manifest 增加 Provider|
|86d758b|9|主工程和配套版本更新，摄像头与 Root 界面修改|
|fbc487b|2|尝试开启 R8|
|500befe|2|回滚上条；未留下 R8 变更|
|2f9cabb|2|Native 日志调整|
|a293a7a|1|配套定位服务修改|
|dbb9d9f|2|配套定位及日志处理|
|da00b29|1|原生模式位置管理修订|
|f64af58|10|原生接口与部署修订、技术文档；标签 v1.7.2 至 v1.7.5 同指此处|
|5d1f191|1|新增图片|
|5ec70eb|1|删除上条图片，无净变更|
|7d72344|1|中文 README 网址更新|
|7c5116a|1|英文 README 网址更新，标签 v1.7.6|

复核命令：`git diff --name-status cde0328 7c5116a`、`git log --reverse --shortstat cde0328..7c5116a`。Root 侧部分旧服务/接口退出，转向共享内存及 Provider，临时关闭 SELinux 的设置被移除。该层的修订不等于设备验证过的修复。本轮差异未改 Developer 服务、位置/路线 VM、Room/SQLite、GeoMath、商业接口、依赖清单或 SDK；没有依据称公开 API 模式获新修复。教程和资源保留为历史参考，不属于独立版操作说明。

## 工程图与下一轮

无 gitlink / Git 子模块。上游根 Gradle `:app` → `:NewBlackbox:Bcore`（Android library，ndk-build）→ `:NewBlackbox:black-reflection` 与注解处理器 `:NewBlackbox:compiler`，后者也依赖 black-reflection；NewBlackbox 目录为随仓库提供的源码。`KailLocationXposed/` 有自己的 settings、wrapper、`:app`，不是根子项目；它与原应用有运行期关联，并非独立版依赖。原主项目含 CMake、预编译地图 SDK、Room/KSP、Firebase、Compose。新增提交文件名及高置信度私钥模式检查未发现新签名材料。下轮从本次固定 SHA 比较，不能把当前 fork HEAD 或标签当新 merge-base 的替代品。

## 交付分支和下次同步

- 本轮基线始终为 `7c5116a266c5fb1d81c77e8b25a3aaba97717349`。`git diff 7c5116a..HEAD -- app KailLocationXposed NewBlackbox` 应为空；复核独立改动用 `git diff --stat 7c5116a..HEAD`。`git diff --stat main..HEAD` 是两个端点实际内容的差异，含上游 17 个提交和旧端独有定制的取舍；`git diff main...HEAD` 从共同祖先算，不等于端点差异。`git log --left-right --cherry-pick --oneline main...HEAD` 可逐个核对分叉。
- 开发分支不是旧 main 的快进后继。不能直接用 main 的既有 PR 合并结果代替此次验证的树。若日后经授权要合入，先在单独集成分支审阅对两个端点的差异，重点检查 `.gitignore`、README、旧用量及原生校验、资产、构建图与 CI 的分支条件；不把旧端商业或原生变更重新带进目标，再完整回归。此次不改 main、不发布、不推标签。旧版随时可从现有备份只读查看，无需重建。
- **仅下一次明确要求更新上游时**，先核对工作树/未提交文件、远端、备份和既有固定点，再查询 upstream 默认分支并 fetch，记录新旧完整 SHA。若相同则停止同步；若旧点不是新点的祖先，先人工审查历史改写；否则逐条检查 `git log --reverse --oneline <old>..<new>`、`git diff --stat <old>..<new>`，重点审查两处共享目录、Wrapper、版本目录和权限/依赖变化。
- 新一轮用隔离分支集成，保留独立入口、只读兼容、许可和构建边界；更新固定点、工作流分支与文档，重跑 README 的构建、成品检查及设备回归后才可推送。不在本轮回放既有 upstream commit，不对 main 做 reset、rebase 或强制推送。

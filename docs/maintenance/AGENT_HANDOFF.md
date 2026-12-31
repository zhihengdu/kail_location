# Kail Location 免费版接力入口

旧 fork 仅局部修改了收费逻辑，本轮从 https://github.com/noellegazelle6/kail_location 的默认分支固定基准 `7c5116a266c5fb1d81c77e8b25a3aaba97717349` 重新隔离可独立运行的本地功能，不继承商业身份。开发分支 `develop/free-edition-20261231`，旧版备份 `backup/pre-sync-20261231-0053`（本地与 origin 均已验证）。原 worktree 留在 main。分支及时间标记统一用 UTC。

1. 先读根 `AGENTS.md` → 本页 → [唯一进度表](TASK_STATE.md) → [验收清单](TASK_PLAN.md)。当前阶段和下一条命令以进度表开头为准。
2. `git worktree list` 找到开发目录（本轮 `../kail_location-free-20261231`）。换机且远端已有开发分支时 `git fetch origin`，仅当尚无本地同名分支/工作树才 `git worktree add --track -b develop/free-edition-20261231 ../kail_location-free-20261231 origin/develop/free-edition-20261231`。执行 AGENTS 的四条只读命令、`git branch -vv`、`git rev-parse HEAD`。
3. 看 [同步](UPSTREAM_SYNC.md)、[定制](CUSTOM_CHANGES.md)、[功能表](FREE_EDITION_MATRIX.md)、[决策](DECISIONS.md)、[构建与测试](BUILD_AND_TEST.md)。IN_PROGRESS 时核对 diff、最近提交、`build/maintenance/` 的本地日志、`gh run list --branch develop/free-edition-20261231`。有 APK 不代表已测；缺退出码不代表失败。新环境没有本地日志时按文档重建未验证部分。
4. 不再次备份、重新定基、覆盖已有改动或把旧版逐文件拷回。不得提交签名或本地配置，不复用上游发布身份，不把安全校验变成恒真；Root 注入、隐藏、Xposed 与沙箱不进入独立版。不对 main 操作、不强推、不自动发布。不同签名不能原地升级；真机未验不能称已通过。

## 验证与交付入口

根 `:app` 已映射到 `standalone/`。从 [中文说明](../../README.md) 或 [English](../../README_EN.md) 进入，不要在历史 `app/` 或配套工程里构建。恢复时先读 TASK_STATE 顶部而不是把检查点日志内已解决的 FAILED 当成新任务；在其他机器上按 README 配置工具链，`build/maintenance/` 下的命令包装与日志不入库。正常推送后用 `git ls-remote origin refs/heads/main refs/heads/backup/pre-sync-20261231-0053 refs/heads/develop/free-edition-20261231` 复核。下轮策略见 [同步记录末节](UPSTREAM_SYNC.md)。

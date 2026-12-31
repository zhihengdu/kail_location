# 下一次同步上游

只在收到新的同步请求后执行。不要从已交付的开发分支继续，也不要用标签推测基线。

## 1. 先确认现场

从 [接力入口](AGENT_HANDOFF.md) 和 [交付状态](TASK_STATE.md) 恢复，检查 `git worktree list --porcelain`、各工作树 `git status -sb`、暂存/未暂存差异、未跟踪文件与在途操作。检查 `git remote -v` 和 `git remote get-url --push --all origin`：唯一写目标是 `zhihengdu/kail_location`；`noellegazelle6/kail_location` 只读。核实已有备份和已合并 PR，不能覆盖旧引用。

```sh
git fetch origin
git ls-remote --heads origin 'backup/*' main
git ls-remote --symref upstream HEAD
```

## 2. 比较固定点，不重放本次历史

本轮上游固定点 `7c5116a266c5fb1d81c77e8b25a3aaba97717349`，不是旧 fork、PR 合并提交或版本号。确认 upstream 默认分支仍为 main 时：

```sh
old=7c5116a266c5fb1d81c77e8b25a3aaba97717349
git fetch --no-tags upstream main
new=$(git rev-parse FETCH_HEAD)
git merge-base --is-ancestor "$old" "$new"
```

若固定点相同即结束；祖先检查失败或默认分支改变先审查历史，不能直接覆盖。否则用 `git log --reverse --oneline "$old..$new"`、`git diff --stat "$old" "$new"` 审查增量。核实新一轮起点 `origin/main` 已含本次交付且无未保存的工作；仅在获授权且敏感文件检查通过后，为**新一轮起点**建未占用的带时间戳备份，普通推送并核对远端 SHA。

## 3. 在隔离分支集成并验证

- 用新的分支与工作树从已核实的 fork 起点集成上游。保留历史，逐项审查冲突和自动合并，尤其是 `settings.gradle.kts`、插件与 Wrapper、共享 `geo` / `views/theme`、Manifest、签名、数据兼容、CI 与双语说明。对照 [定制](CUSTOM_CHANGES.md)、[功能表](FREE_EDITION_MATRIX.md) 和 [决策](DECISIONS.md)，不要误启原应用构建图。
- 按 [构建记录](BUILD_AND_TEST.md) 复验测试、Lint、两种 APK 与权限、签名、内容。版本或共享文件集变更时同步核对 `scripts/verify_free.py`，不可降低校验来通过构建。区分设备测试、模拟器和未测项。
- 更新固定点与接力文档。工作流对本轮开发分支的 push 条件不会自动匹配新分支；新分支可用 `gh workflow run free-android.yml --repo zhihengdu/kail_location --ref <新分支>`，核对 SHA、运行事件、实际 job 和产物。仅在另获合并授权后，创建同仓 PR、确认合成树和全部检查、合并后再验 main。不要向上游提 PR、推送或发布。
- 最后归档产物，完成维护文档及其 CI，复核备份和祖先。仅清理明确获授权且已合入的本轮临时环境，不重用本次工作树路径或删除备份。

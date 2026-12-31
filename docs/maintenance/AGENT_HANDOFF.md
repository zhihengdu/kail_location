# Kail Location Free 接力入口

**从 fork 的 `main` 读取交付成果。** [PR #1](https://github.com/zhihengdu/kail_location/pull/1) 的开发头为 `77525d07027299e108566e104a866561dca05ee9`。`develop/free-edition-20261231` 和 `../kail_location-free-20261231` 是历史交付标识，不是长期维护入口。不要因为临时分支不存在而重新建分支、重发 PR 或重做合并。

1. 先读根 [AGENTS.md](../../AGENTS.md) → 本页 → [交付状态](TASK_STATE.md) → [验收清单](TASK_PLAN.md)。运行 `git remote -v`、`git worktree list --porcelain`、`git status -sb`、`git branch -avv` 和 `git log -10 --oneline`，分别检查暂存/未暂存差异。恢复以实际 Git、同仓 PR、CI 和本机检查点为准，不以历史日志中的待办或失败作结论。
2. 只写 `zhihengdu/kail_location`，`upstream` 只读。旧版 `backup/pre-sync-20261231-0053` 永久保留。不要复制旧版五个文件、改写发布身份、覆盖未提交工作或自动发布。没有新授权时勿改 main 或删除引用。
3. 构建从 [中文说明](../../README.md) / [English](../../README_EN.md) 开始。根 `:app` 实际是 `standalone/`，不是上游 `app/`。只使用系统明确授权的公开能力，不伪造服务授权，不引入注入、隐藏或商业 SDK。Release 未签名，不能直接安装；同 ID 也不保证能升级。
4. 查看 [上游与合并](UPSTREAM_SYNC.md)、[定制](CUSTOM_CHANGES.md)、[功能表](FREE_EDITION_MATRIX.md)、[决策](DECISIONS.md) 和 [验证、产物与已知限制](BUILD_AND_TEST.md)。下一次同步单独按 [NEXT_UPSTREAM_SYNC.md](NEXT_UPSTREAM_SYNC.md) 进行，先比较上游固定点。

# 独立免费版工作约定

恢复前依序阅读本文件、[接力入口](docs/maintenance/AGENT_HANDOFF.md)、[实际状态](docs/maintenance/TASK_STATE.md)、[任务计划](docs/maintenance/TASK_PLAN.md)。在正确的 worktree 执行：

```sh
git status --short --branch
git log -10 --oneline
git diff --stat
git diff --cached --stat
```

只在开发分支工作。保留未提交、暂存、未跟踪及其他模型的工作，不重置、不强推、不改 main、不发布。先核对状态、提交、工作流和本地日志再恢复 IN_PROGRESS；不要重复已验证步骤。切换阶段前在 TASK_STATE 记操作、基线和验收标准；构建前记命令和日志位置，之后记录退出码、验证范围和下一步。提交前分别检查暂存/未暂存差异和 `git diff --check`。不要提交密钥、密码、SDK 本地路径或构建物。仅保留需用户主动授权的 Android 公共 API，不引入账号模拟、第三方凭据、注入或隐蔽组件。保留 GPL 及来源说明。

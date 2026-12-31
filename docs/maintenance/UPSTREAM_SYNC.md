# 本轮 Git 事实（2026-12-31 UTC）

|对象|分支 / 位置|SHA|
|---|---|---|
|本地与 origin 默认分支|main|`8cea53adbc97cea0f47d42791d919f90f6be5507`|
|本地与远端备份|backup/pre-sync-20261231-0053|`8cea53adbc97cea0f47d42791d919f90f6be5507`|
|共同祖先|merge-base|`cde0328428e004471a273080bb8d0baff19a44e3`|
|upstream 默认分支|main（v1.7.6）|`7c5116a266c5fb1d81c77e8b25a3aaba97717349`|

origin 为 zhihengdu/kail_location，upstream 为 noellegazelle6/kail_location。先检查原仓库 304 个提交和工作树，历史路径与常见私钥/token 模式检查未发现私钥文件；已有上游 `app/google-services.json` 客户端配置，非本次新增，不用于独立版。此检查非完整安全审计。原工作区、索引及未跟踪均空，main 与远端相同，无须快照。备份只为 origin 现有提交新增引用；第一次 zsh refspec 展开错误未推送，修正后 `git ls-remote` 验证一致。`git fetch origin`、`git fetch upstream --tags`、`git ls-remote --symref ... HEAD` 和 `git remote set-head ... -a` 验证默认分支；`git rev-list --left-right --count` 为 1 / 17。新工作树直接从上游 SHA 开分支，不合并旧 main。

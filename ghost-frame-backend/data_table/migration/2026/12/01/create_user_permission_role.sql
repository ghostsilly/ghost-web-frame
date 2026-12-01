-- ============================================================
-- 脚本作用：新建 user_permission_role 表（用户与权限角色多对多）
-- Description: Create user_permission_role join table
-- Author: silly-ghost
-- Created: 2026-12-01
-- ============================================================

CREATE TABLE `user_permission_role` (
  `id`                  bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`             bigint       NOT NULL COMMENT '用户 ID',
  `username`            varchar(50)  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户名，冗余自 user.username',
  `permission_role_id`  bigint       NOT NULL COMMENT '权限角色 ID',
  `role_code`           varchar(50)  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色编码，冗余自 permission_role.code',
  `role_name`           varchar(50)  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色名称，冗余自 permission_role.name',
  `created_date`        datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `created_by`          bigint       NULL DEFAULT NULL COMMENT '创建人 ID',
  `updated_date`        datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `updated_by`          bigint       NULL DEFAULT NULL COMMENT '更新人 ID',
  `deleted`             tinyint      NOT NULL DEFAULT 0 COMMENT '删除状态：0-未删，1-已删',
  `remark`              varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`)
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT = '用户与权限角色关联表'
  ROW_FORMAT = Dynamic;

CREATE UNIQUE INDEX `uk_upr_user_role` ON `user_permission_role` (`user_id` ASC, `permission_role_id` ASC) USING BTREE;
CREATE INDEX         `idx_upr_role_id`  ON `user_permission_role` (`permission_role_id` ASC) USING BTREE;
CREATE INDEX         `idx_upr_deleted`  ON `user_permission_role` (`deleted` ASC) USING BTREE;

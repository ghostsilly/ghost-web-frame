-- ============================================================
-- 脚本作用：新建 permission_role 表（权限角色，与账号类型 UserRole 分开）
-- Description: Create permission_role table, separate from account type UserRole
-- Author: silly-ghost
-- Created: 2026-12-01
-- ============================================================

CREATE TABLE `permission_role` (
  `id`            bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name`          varchar(50)  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色名称',
  `code`          varchar(50)  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色编码',
  `status`        tinyint      NOT NULL DEFAULT 1 COMMENT '状态：1-启用，0-停用',
  `created_date`  datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `created_by`    bigint       NULL DEFAULT NULL COMMENT '创建人 ID',
  `updated_date`  datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `updated_by`    bigint       NULL DEFAULT NULL COMMENT '更新人 ID',
  `deleted`       tinyint      NOT NULL DEFAULT 0 COMMENT '删除状态：0-未删，1-已删',
  `remark`        varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`)
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  COMMENT = '权限角色表'
  ROW_FORMAT = Dynamic;

CREATE UNIQUE INDEX `uk_pr_code`    ON `permission_role` (`code` ASC) USING BTREE;
CREATE INDEX         `idx_pr_status`  ON `permission_role` (`status` ASC) USING BTREE;
CREATE INDEX         `idx_pr_deleted` ON `permission_role` (`deleted` ASC) USING BTREE;

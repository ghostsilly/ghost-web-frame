-- ============================================================
-- 脚本作用：新建 permission_role_menu 表（权限角色与菜单多对多）
-- Description: Create permission_role_menu join table
-- Author: silly-ghost
-- Created: 2026-12-01
-- ============================================================

CREATE TABLE `permission_role_menu` (
  `id`                  bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `permission_role_id`  bigint       NOT NULL COMMENT '权限角色 ID',
  `role_code`           varchar(50)  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色编码，冗余自 permission_role.code',
  `menu_id`             bigint       NOT NULL COMMENT '菜单 ID',
  `menu_name`           varchar(50)  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '菜单名称，冗余自 menu.name',
  `menu_type`           varchar(20)  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '菜单类型，冗余自 menu.type：DIR/PAGE/BUTTON',
  `route_name`          varchar(64)  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '前端路由 name，冗余自 menu.route_name',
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
  COMMENT = '权限角色与菜单关联表'
  ROW_FORMAT = Dynamic;

CREATE UNIQUE INDEX `uk_prm_role_menu` ON `permission_role_menu` (`permission_role_id` ASC, `menu_id` ASC) USING BTREE;
CREATE INDEX         `idx_prm_menu_id`  ON `permission_role_menu` (`menu_id` ASC) USING BTREE;
CREATE INDEX         `idx_prm_deleted`  ON `permission_role_menu` (`deleted` ASC) USING BTREE;

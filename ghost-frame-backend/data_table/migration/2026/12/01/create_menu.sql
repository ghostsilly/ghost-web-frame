-- ============================================================
-- 脚本作用：新建 menu 表（菜单树：目录、页面、按钮）
-- Description: Create menu table for directory, page, and button nodes
-- Author: silly-ghost
-- Created: 2026-12-01
-- ============================================================

CREATE TABLE `menu` (
  `id`            bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `parent_id`     bigint       NULL DEFAULT NULL COMMENT '父菜单 ID，空表示根节点',
  `name`          varchar(50)  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '菜单名称',
  `type`          varchar(20)  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '类型：DIR-目录，PAGE-页面，BUTTON-按钮',
  `route_name`    varchar(64)  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '前端路由 name，与 router 的 name 一致；目录和按钮为空',
  `icon`          varchar(64)  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '图标名，对应 @element-plus/icons-vue',
  `sort_order`    int          NOT NULL DEFAULT 0 COMMENT '同级排序，小的在前',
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
  COMMENT = '菜单表'
  ROW_FORMAT = Dynamic;

CREATE INDEX `idx_menu_parent_id` ON `menu` (`parent_id` ASC) USING BTREE;
CREATE INDEX `idx_menu_type`      ON `menu` (`type` ASC) USING BTREE;
CREATE INDEX `idx_menu_status`    ON `menu` (`status` ASC) USING BTREE;
CREATE INDEX `idx_menu_deleted`   ON `menu` (`deleted` ASC) USING BTREE;

-- ============================================================
-- 脚本作用：删除 menu 表已废弃的 icon 字段
-- Description: Drop the abandoned icon column from menu
-- Author: silly-ghost
-- Created: 2026-12-03
-- ============================================================

ALTER TABLE `menu` DROP COLUMN `icon`;

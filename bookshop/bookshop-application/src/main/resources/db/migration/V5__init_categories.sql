-- =========================================================================
-- V5__init_categories.sql
-- 初始化常见分类(一级 + 二级)
-- =========================================================================

INSERT INTO t_category(parent_id, name, sort) VALUES
 (0, '文学', 1),
 (0, '科技', 2),
 (0, '教育', 3),
 (0, '童书', 4),
 (0, '经管', 5),
 (0, '生活', 6);

-- 子分类(用临时表保存一级 ID)
DROP TEMPORARY TABLE IF EXISTS tmp_c;
CREATE TEMPORARY TABLE tmp_c(name VARCHAR(64) PRIMARY KEY, id BIGINT);

INSERT INTO t_category(parent_id, name, sort)
SELECT t.id, c.name, c.sort
FROM (
  VALUES
    ROW('文学', '小说', 1),
    ROW('文学', '散文', 2),
    ROW('文学', '诗歌', 3),
    ROW('科技', '计算机', 1),
    ROW('科技', '医学', 2),
    ROW('科技', '工程', 3),
    ROW('教育', '考研', 1),
    ROW('教育', '外语', 2),
    ROW('教育', '中小学教辅', 3),
    ROW('童书', '绘本', 1),
    ROW('童书', '科普', 2),
    ROW('童书', '童话', 3),
    ROW('经管', '商业', 1),
    ROW('经管', '理财', 2),
    ROW('生活', '美食', 1),
    ROW('生活', '旅游', 2)
) AS c(parent_name, name, sort)
JOIN t_category t ON t.parent_id = 0 AND t.name = c.parent_name AND t.deleted = 0;

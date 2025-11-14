-- 删除特定游戏记录
-- 使用前请先备份数据库！

USE garbage_classification;

-- 查看要删除的记录（确认）
SELECT * FROM game_record WHERE player_name = '1111';

-- 删除用户"1111"的所有游戏记录
DELETE FROM game_record WHERE player_name = '1111';

-- 或者只删除特定分数的记录（更精确）
-- DELETE FROM game_record WHERE player_name = '1111' AND score = 5610;

-- 验证删除结果
SELECT COUNT(*) FROM game_record WHERE player_name = '1111';

-- 查看当前所有游戏记录
SELECT player_name, score, game_mode, game_date FROM game_record ORDER BY game_date DESC LIMIT 20;

-- 品类
INSERT INTO category (id, name, sort_order) VALUES
(1, 'CPU', 1),
(2, '主板', 2),
(3, '显卡', 3),
(4, '内存', 4),
(5, '硬盘', 5),
(6, '机箱', 6),
(7, '电源', 7),
(8, '散热器', 8);

-- CPU
INSERT INTO component (category_id, name, brand, specs, price_min, price_max, search_keyword, status) VALUES
(1, 'i5-14600KF 散片', 'Intel', '{"cores":14,"threads":20,"socket":"LGA1700"}', 1800, 2000, 'i5-14600KF 散片', 1),
(1, 'i7-14700KF 散片', 'Intel', '{"cores":20,"threads":28,"socket":"LGA1700"}', 2500, 2800, 'i7-14700KF 散片', 1),
(1, 'R5 7500F 散片', 'AMD', '{"cores":6,"threads":12,"socket":"AM5"}', 900, 1050, 'R5-7500F 散片', 1),
(1, 'R7 7800X3D 散片', 'AMD', '{"cores":8,"threads":16,"socket":"AM5"}', 2200, 2500, 'R7-7800X3D 散片', 1);

-- 主板
INSERT INTO component (category_id, name, brand, specs, price_min, price_max, search_keyword, status) VALUES
(2, '华硕 TUF GAMING B760M-PLUS WIFI II', '华硕', '{"socket":"LGA1700","chipset":"B760","form_factor":"M-ATX"}', 1000, 1150, '华硕 TUF B760M-PLUS WIFI II', 1),
(2, '微星 MAG B760M MORTAR WIFI II', '微星', '{"socket":"LGA1700","chipset":"B760","form_factor":"M-ATX"}', 950, 1100, '微星 MAG B760M MORTAR WIFI II', 1),
(2, '技嘉 B650M AORUS ELITE AX', '技嘉', '{"socket":"AM5","chipset":"B650","form_factor":"M-ATX"}', 1100, 1250, '技嘉 B650M AORUS ELITE AX', 1);

-- 显卡
INSERT INTO component (category_id, name, brand, specs, price_min, price_max, search_keyword, status) VALUES
(3, '七彩虹 iGame RTX 4070 SUPER Ultra W OC 12G', '七彩虹', '{"vram":"12GB","chip":"RTX 4070 SUPER"}', 4500, 4900, '七彩虹 RTX 4070 SUPER', 1),
(3, '华硕 TUF RTX 4070 Ti SUPER O16G GAMING', '华硕', '{"vram":"16GB","chip":"RTX 4070 Ti SUPER"}', 6200, 6700, '华硕 RTX 4070 Ti SUPER', 1),
(3, '微星 RTX 4060 Ti GAMING X 8G', '微星', '{"vram":"8GB","chip":"RTX 4060 Ti"}', 2800, 3100, '微星 RTX 4060 Ti', 1);

-- 内存
INSERT INTO component (category_id, name, brand, specs, price_min, price_max, search_keyword, status) VALUES
(4, '金士顿 FURY Beast DDR5 6000 16GB×2', '金士顿', '{"type":"DDR5","speed":6000,"capacity":"32GB(16G×2)"}', 650, 750, '金士顿 DDR5 6000 16G×2', 1),
(4, '芝奇 Trident Z5 RGB DDR5 6400 16GB×2', '芝奇', '{"type":"DDR5","speed":6400,"capacity":"32GB(16G×2)"}', 750, 850, '芝奇 DDR5 6400 16G×2', 1),
(4, '光威 天策 DDR5 6000 16GB×2', '光威', '{"type":"DDR5","speed":6000,"capacity":"32GB(16G×2)"}', 550, 620, '光威 DDR5 6000 16G×2', 1);

-- 硬盘
INSERT INTO component (category_id, name, brand, specs, price_min, price_max, search_keyword, status) VALUES
(5, '三星 990 PRO 1TB', '三星', '{"type":"NVMe","capacity":"1TB","interface":"PCIe 4.0"}', 600, 700, '三星 990 PRO 1TB', 1),
(5, '致态 TiPlus7100 1TB', '致态', '{"type":"NVMe","capacity":"1TB","interface":"PCIe 4.0"}', 450, 520, '致态 TiPlus7100 1TB', 1),
(5, '西部数据 SN770 1TB', '西部数据', '{"type":"NVMe","capacity":"1TB","interface":"PCIe 4.0"}', 420, 480, '西数 SN770 1TB', 1);

-- 机箱
INSERT INTO component (category_id, name, brand, specs, price_min, price_max, search_keyword, status) VALUES
(6, '联力 LANCOOL 216', '联力', '{"form_factor":"ATX","type":"中塔"}', 400, 480, '联力 LANCOOL 216', 1),
(6, '乔思伯 D31 MESH', '乔思伯', '{"form_factor":"M-ATX","type":"紧凑型"}', 250, 320, '乔思伯 D31 MESH', 1),
(6, '先马 黑洞', '先马', '{"form_factor":"ATX","type":"中塔静音"}', 200, 260, '先马 黑洞', 1);

-- 电源
INSERT INTO component (category_id, name, brand, specs, price_min, price_max, search_keyword, status) VALUES
(7, '海韵 FOCUS GX-750', '海韵', '{"wattage":750,"rating":"80Plus Gold","modular":"全模组"}', 650, 750, '海韵 FOCUS GX-750', 1),
(7, '振华 LEADEX III 650W', '振华', '{"wattage":650,"rating":"80Plus Gold","modular":"全模组"}', 500, 580, '振华 LEADEX III 650W', 1),
(7, '长城 G7 650W', '长城', '{"wattage":650,"rating":"80Plus Gold","modular":"全模组"}', 400, 480, '长城 G7 650W', 1);

-- 散热器
INSERT INTO component (category_id, name, brand, specs, price_min, price_max, search_keyword, status) VALUES
(8, '利民 PA120 SE', '利民', '{"type":"风冷","height":155}', 130, 160, '利民 PA120 SE', 1),
(8, '九州风神 玄冰400', '九州风神', '{"type":"风冷","height":155}', 70, 90, '九州风神 玄冰400', 1),
(8, '瓦尔基里 C360', '瓦尔基里', '{"type":"360水冷","radiator":360}', 350, 420, '瓦尔基里 C360', 1);

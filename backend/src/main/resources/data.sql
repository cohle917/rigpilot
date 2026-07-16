-- 品类
INSERT IGNORE INTO category (id, name, sort_order) VALUES
(1, 'CPU', 1),
(2, '主板', 2),
(3, '显卡', 3),
(4, '内存', 4),
(5, '硬盘', 5),
(6, '机箱', 6),
(7, '电源', 7),
(8, '散热器', 8);

-- CPU (10款)
INSERT IGNORE INTO component (category_id, name, brand, specs, price_min, price_max, search_keyword, status) VALUES
(1, 'i5-12400F 散片', 'Intel', '{"cores":6,"threads":12,"socket":"LGA1700"}', 600, 720, 'i5-12400F 散片', 1),
(1, 'i5-12600KF 散片', 'Intel', '{"cores":10,"threads":16,"socket":"LGA1700"}', 980, 1100, 'i5-12600KF 散片', 1),
(1, 'i5-13600KF 散片', 'Intel', '{"cores":14,"threads":20,"socket":"LGA1700"}', 1450, 1650, 'i5-13600KF 散片', 1),
(1, 'i5-14600KF 散片', 'Intel', '{"cores":14,"threads":20,"socket":"LGA1700"}', 1800, 2000, 'i5-14600KF 散片', 1),
(1, 'i7-14700KF 散片', 'Intel', '{"cores":20,"threads":28,"socket":"LGA1700"}', 2500, 2800, 'i7-14700KF 散片', 1),
(1, 'i9-14900KF 散片', 'Intel', '{"cores":24,"threads":32,"socket":"LGA1700"}', 3900, 4300, 'i9-14900KF 散片', 1),
(1, 'R5 5600 散片', 'AMD', '{"cores":6,"threads":12,"socket":"AM4"}', 480, 580, 'R5-5600 散片', 1),
(1, 'R5 7500F 散片', 'AMD', '{"cores":6,"threads":12,"socket":"AM5"}', 900, 1050, 'R5-7500F 散片', 1),
(1, 'R7 7800X3D 散片', 'AMD', '{"cores":8,"threads":16,"socket":"AM5"}', 2200, 2500, 'R7-7800X3D 散片', 1),
(1, 'R9 7950X3D 散片', 'AMD', '{"cores":16,"threads":32,"socket":"AM5"}', 4200, 4600, 'R9-7950X3D 散片', 1);

-- 主板 (10款)
INSERT IGNORE INTO component (category_id, name, brand, specs, price_min, price_max, search_keyword, status) VALUES
(2, '华硕 TUF GAMING B760M-PLUS WIFI II', '华硕', '{"socket":"LGA1700","chipset":"B760","form_factor":"M-ATX"}', 1000, 1150, '华硕 TUF B760M-PLUS WIFI II', 1),
(2, '华硕 TUF GAMING B650M-PLUS WIFI', '华硕', '{"socket":"AM5","chipset":"B650","form_factor":"M-ATX"}', 1150, 1300, '华硕 TUF B650M-PLUS WIFI', 1),
(2, '微星 MAG B760M MORTAR WIFI II', '微星', '{"socket":"LGA1700","chipset":"B760","form_factor":"M-ATX"}', 950, 1100, '微星 MAG B760M MORTAR WIFI II', 1),
(2, '微星 B650M GAMING PLUS WIFI', '微星', '{"socket":"AM5","chipset":"B650","form_factor":"M-ATX"}', 850, 980, '微星 B650M GAMING PLUS WIFI', 1),
(2, '技嘉 B650M AORUS ELITE AX', '技嘉', '{"socket":"AM5","chipset":"B650","form_factor":"M-ATX"}', 1100, 1250, '技嘉 B650M AORUS ELITE AX', 1),
(2, '技嘉 B760M AORUS ELITE AX', '技嘉', '{"socket":"LGA1700","chipset":"B760","form_factor":"M-ATX"}', 950, 1100, '技嘉 B760M AORUS ELITE AX', 1),
(2, '华硕 ROG STRIX B760-A GAMING WIFI', '华硕', '{"socket":"LGA1700","chipset":"B760","form_factor":"ATX"}', 1400, 1600, '华硕 ROG STRIX B760-A GAMING WIFI', 1),
(2, '华硕 ROG STRIX B650-A GAMING WIFI', '华硕', '{"socket":"AM5","chipset":"B650","form_factor":"ATX"}', 1550, 1750, '华硕 ROG STRIX B650-A GAMING WIFI', 1),
(2, '微星 PRO B760M-G DDR4', '微星', '{"socket":"LGA1700","chipset":"B760","form_factor":"M-ATX"}', 550, 650, '微星 PRO B760M-G DDR4', 1),
(2, '铭瑄 MS-终结者 B760M D4', '铭瑄', '{"socket":"LGA1700","chipset":"B760","form_factor":"M-ATX"}', 500, 600, '铭瑄 终结者 B760M D4', 1);

-- 显卡 (12款)
INSERT IGNORE INTO component (category_id, name, brand, specs, price_min, price_max, search_keyword, status) VALUES
(3, '七彩虹 iGame RTX 4060 Ultra W OC 8G', '七彩虹', '{"vram":"8GB","chip":"RTX 4060"}', 2200, 2500, '七彩虹 RTX 4060 Ultra', 1),
(3, '七彩虹 iGame RTX 4070 SUPER Ultra W OC 12G', '七彩虹', '{"vram":"12GB","chip":"RTX 4070 SUPER"}', 4500, 4900, '七彩虹 RTX 4070 SUPER', 1),
(3, '七彩虹 iGame RTX 4070 Ti SUPER Advanced OC 16G', '七彩虹', '{"vram":"16GB","chip":"RTX 4070 Ti SUPER"}', 5900, 6400, '七彩虹 RTX 4070 Ti SUPER', 1),
(3, '七彩虹 iGame RTX 4080 SUPER Advanced OC 16G', '七彩虹', '{"vram":"16GB","chip":"RTX 4080 SUPER"}', 7800, 8500, '七彩虹 RTX 4080 SUPER', 1),
(3, '华硕 TUF RTX 4070 Ti SUPER O16G GAMING', '华硕', '{"vram":"16GB","chip":"RTX 4070 Ti SUPER"}', 6200, 6700, '华硕 TUF RTX 4070 Ti SUPER', 1),
(3, '微星 RTX 4060 Ti GAMING X 8G', '微星', '{"vram":"8GB","chip":"RTX 4060 Ti"}', 2800, 3100, '微星 RTX 4060 Ti GAMING X', 1),
(3, '微星 RTX 4070 SUPER GAMING X SLIM 12G', '微星', '{"vram":"12GB","chip":"RTX 4070 SUPER"}', 4600, 5000, '微星 RTX 4070 SUPER GAMING', 1),
(3, '蓝宝石 RX 7900 XT 20G 超白金', '蓝宝石', '{"vram":"20GB","chip":"RX 7900 XT"}', 5500, 6000, '蓝宝石 RX 7900 XT 超白金', 1),
(3, '蓝宝石 RX 7800 XT 16G 超白金', '蓝宝石', '{"vram":"16GB","chip":"RX 7800 XT"}', 3500, 3900, '蓝宝石 RX 7800 XT 超白金', 1),
(3, '撼讯 RX 6750 GRE 12G 暗黑犬', '撼讯', '{"vram":"12GB","chip":"RX 6750 GRE"}', 2000, 2300, '撼讯 RX 6750 GRE 暗黑犬', 1),
(3, '技嘉 RTX 4060 EAGLE OC 8G', '技嘉', '{"vram":"8GB","chip":"RTX 4060"}', 2100, 2400, '技嘉 RTX 4060 EAGLE', 1),
(3, '铭瑄 RTX 4060 Ti iCraft OC 8G', '铭瑄', '{"vram":"8GB","chip":"RTX 4060 Ti"}', 2700, 3000, '铭瑄 RTX 4060 Ti iCraft', 1);

-- 内存 (8款)
INSERT IGNORE INTO component (category_id, name, brand, specs, price_min, price_max, search_keyword, status) VALUES
(4, '金士顿 FURY Beast DDR5 6000 16GB×2', '金士顿', '{"type":"DDR5","speed":6000,"capacity":"32GB(16G×2)"}', 650, 750, '金士顿 DDR5 6000 16G×2', 1),
(4, '金士顿 FURY Beast DDR4 3600 16GB×2', '金士顿', '{"type":"DDR4","speed":3600,"capacity":"32GB(16G×2)"}', 400, 480, '金士顿 DDR4 3600 16G×2', 1),
(4, '芝奇 Trident Z5 RGB DDR5 6400 16GB×2', '芝奇', '{"type":"DDR5","speed":6400,"capacity":"32GB(16G×2)"}', 750, 850, '芝奇 DDR5 6400 16G×2', 1),
(4, '光威 天策 DDR5 6000 16GB×2', '光威', '{"type":"DDR5","speed":6000,"capacity":"32GB(16G×2)"}', 550, 620, '光威 DDR5 6000 16G×2', 1),
(4, '光威 天策 DDR4 3200 16GB×2', '光威', '{"type":"DDR4","speed":3200,"capacity":"32GB(16G×2)"}', 300, 380, '光威 DDR4 3200 16G×2', 1),
(4, '阿斯加特 女武神 DDR5 6000 16GB×2 RGB', '阿斯加特', '{"type":"DDR5","speed":6000,"capacity":"32GB(16G×2)"}', 580, 680, '阿斯加特 女武神 DDR5 6000', 1),
(4, '英睿达 铂胜 DDR5 6000 16GB×2', '英睿达', '{"type":"DDR5","speed":6000,"capacity":"32GB(16G×2)"}', 600, 700, '英睿达 DDR5 6000 16G×2', 1),
(4, '宏碁 掠夺者 Pallas II DDR5 6000 16GB×2', '宏碁', '{"type":"DDR5","speed":6000,"capacity":"32GB(16G×2)"}', 620, 720, '宏碁 掠夺者 DDR5 6000', 1);

-- 硬盘 (8款)
INSERT IGNORE INTO component (category_id, name, brand, specs, price_min, price_max, search_keyword, status) VALUES
(5, '三星 990 PRO 1TB', '三星', '{"type":"NVMe","capacity":"1TB","interface":"PCIe 4.0"}', 600, 700, '三星 990 PRO 1TB', 1),
(5, '三星 990 PRO 2TB', '三星', '{"type":"NVMe","capacity":"2TB","interface":"PCIe 4.0"}', 1100, 1300, '三星 990 PRO 2TB', 1),
(5, '致态 TiPlus7100 1TB', '致态', '{"type":"NVMe","capacity":"1TB","interface":"PCIe 4.0"}', 450, 520, '致态 TiPlus7100 1TB', 1),
(5, '致态 TiPro7000 1TB', '致态', '{"type":"NVMe","capacity":"1TB","interface":"PCIe 4.0"}', 500, 580, '致态 TiPro7000 1TB', 1),
(5, '西部数据 SN770 1TB', '西部数据', '{"type":"NVMe","capacity":"1TB","interface":"PCIe 4.0"}', 420, 480, '西部数据 SN770 1TB', 1),
(5, '西部数据 SN850X 1TB', '西部数据', '{"type":"NVMe","capacity":"1TB","interface":"PCIe 4.0"}', 580, 680, '西部数据 SN850X 1TB', 1),
(5, '铠侠 RC20 1TB', '铠侠', '{"type":"NVMe","capacity":"1TB","interface":"PCIe 3.0"}', 320, 380, '铠侠 RC20 1TB', 1),
(5, '宏碁 掠夺者 GM7 1TB', '宏碁', '{"type":"NVMe","capacity":"1TB","interface":"PCIe 4.0"}', 380, 450, '宏碁 掠夺者 GM7 1TB', 1);

-- 机箱 (8款)
INSERT IGNORE INTO component (category_id, name, brand, specs, price_min, price_max, search_keyword, status) VALUES
(6, '联力 LANCOOL 216', '联力', '{"form_factor":"ATX","type":"中塔"}', 400, 480, '联力 LANCOOL 216', 1),
(6, '联力 LANCOOL III', '联力', '{"form_factor":"ATX","type":"中塔"}', 650, 780, '联力 LANCOOL III', 1),
(6, '乔思伯 D31 MESH', '乔思伯', '{"form_factor":"M-ATX","type":"紧凑型"}', 250, 320, '乔思伯 D31 MESH', 1),
(6, '乔思伯 D41 MESH', '乔思伯', '{"form_factor":"ATX","type":"紧凑型"}', 300, 380, '乔思伯 D41 MESH', 1),
(6, '先马 黑洞', '先马', '{"form_factor":"ATX","type":"中塔静音"}', 200, 260, '先马 黑洞', 1),
(6, '先马 颜之神', '先马', '{"form_factor":"ATX","type":"中塔"}', 180, 240, '先马 颜之神', 1),
(6, '追风者 G500A', '追风者', '{"form_factor":"ATX","type":"中塔"}', 500, 600, '追风者 G500A', 1),
(6, '海盗船 4000D AIRFLOW', '海盗船', '{"form_factor":"ATX","type":"中塔"}', 550, 650, '海盗船 4000D AIRFLOW', 1);

-- 电源 (8款)
INSERT IGNORE INTO component (category_id, name, brand, specs, price_min, price_max, search_keyword, status) VALUES
(7, '海韵 FOCUS GX-750', '海韵', '{"wattage":750,"rating":"80Plus Gold","modular":"全模组"}', 650, 750, '海韵 FOCUS GX-750', 1),
(7, '海韵 FOCUS GX-850', '海韵', '{"wattage":850,"rating":"80Plus Gold","modular":"全模组"}', 750, 880, '海韵 FOCUS GX-850', 1),
(7, '振华 LEADEX III 650W', '振华', '{"wattage":650,"rating":"80Plus Gold","modular":"全模组"}', 500, 580, '振华 LEADEX III 650W', 1),
(7, '振华 LEADEX III 850W', '振华', '{"wattage":850,"rating":"80Plus Gold","modular":"全模组"}', 650, 750, '振华 LEADEX III 850W', 1),
(7, '长城 G7 650W', '长城', '{"wattage":650,"rating":"80Plus Gold","modular":"全模组"}', 400, 480, '长城 G7 650W', 1),
(7, '长城 G7 750W', '长城', '{"wattage":750,"rating":"80Plus Gold","modular":"全模组"}', 500, 580, '长城 G7 750W', 1),
(7, '酷冷至尊 V750 GOLD V2', '酷冷至尊', '{"wattage":750,"rating":"80Plus Gold","modular":"全模组"}', 550, 680, '酷冷至尊 V750 GOLD', 1),
(7, '鑫谷 GM750W', '鑫谷', '{"wattage":750,"rating":"80Plus Gold","modular":"全模组"}', 420, 500, '鑫谷 GM750W', 1);

-- 散热器 (8款)
INSERT IGNORE INTO component (category_id, name, brand, specs, price_min, price_max, search_keyword, status) VALUES
(8, '利民 PA120 SE', '利民', '{"type":"风冷","height":155}', 130, 160, '利民 PA120 SE', 1),
(8, '利民 FC140', '利民', '{"type":"风冷","height":160}', 200, 250, '利民 FC140', 1),
(8, '九州风神 玄冰400', '九州风神', '{"type":"风冷","height":155}', 70, 90, '九州风神 玄冰400', 1),
(8, '九州风神 大霜塔V5', '九州风神', '{"type":"风冷","height":160}', 180, 220, '九州风神 大霜塔V5', 1),
(8, '瓦尔基里 C360', '瓦尔基里', '{"type":"360水冷","radiator":360}', 350, 420, '瓦尔基里 C360', 1),
(8, '瓦尔基里 A360', '瓦尔基里', '{"type":"360水冷","radiator":360}', 280, 350, '瓦尔基里 A360', 1),
(8, '九州风神 LS720', '九州风神', '{"type":"360水冷","radiator":360}', 500, 600, '九州风神 LS720', 1),
(8, '酷冷至尊 冰神B360', '酷冷至尊', '{"type":"360水冷","radiator":360}', 400, 480, '酷冷至尊 冰神B360', 1);

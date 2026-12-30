/* ==========================================================================
   哈尔滨工程大学 · 哈军工红色基因库（红色资源检索系统）
   基于《哈军工红色基因库目录2025.01.13.xlsx》整理的真实馆藏示范数据、
   十类资源架构、动态水印引擎与轻提示工具
   ========================================================================== */

window.RedArchive = (function () {
  const CURRENT_USER = {
    name: "张明远",
    uid: "2023010428",
    dept: "船舶工程学院",
    role: "师生用户",
    adminName: "林志华",
    adminId: "ADM-004",
    adminRole: "党委宣传部管理员",
    today: "2026-12-09"
  };

  // 甲方十个方面资源分类（结合 Excel 7个已有目录 + 3个扩展模块）
  const CATEGORIES = [
    { key: "all",     label: "全部",     total: 694 },
    { key: "paper",   label: "论文",     total: 220 },
    { key: "journal", label: "报刊",     total: 270 },
    { key: "book",    label: "书籍",     total: 67  },
    { key: "video",   label: "视频",     total: 48  },
    { key: "film",    label: "影视作品", total: 14  },
    { key: "relic",   label: "文物",     total: 50  },
    { key: "story",   label: "红色故事", total: 64  },
    { key: "archive", label: "档案史料", total: 38  },
    { key: "venue",   label: "文化场馆", total: 12  },
    { key: "media",   label: "媒体报道", total: 45  }
  ];

  // 真实馆藏示范记录（直接取材自《哈军工红色基因库目录2025.01.13.xlsx》）
  const RESOURCES = [
    {
      id: 1,
      code: "HJG-WW-1954-001",
      title: "1954年毛泽东签发的哈军工副院长任命书",
      typeKey: "relic",
      typeLabel: "文物",
      mediaType: "relic",
      mediaLabel: "文物图录",
      ext: "PDF",
      size: "18.6 MB",
      pages: "6 页高清图录",
      year: 1954,
      dateText: "1954年",
      createTime: "2025-01-13",
      views: 4620,
      downloads: 1684,
      recommended: true,
      parseStatus: "已完成",
      hasVisualCover: true,
      cover: "assets/cover-doc.jpg",
      author: "哈军工纪念馆馆藏",
      source: "哈军工纪念馆 · 一级文物",
      metaLine: "一级文物 · 质地：纸质 · 尺寸：长40.60 × 宽35.30 cm · 完残程度：完整",
      tags: ["一级文物", "建院史料", "哈军工精神"],
      summary: "中央人民政府主席毛泽东于1954年亲笔签发的中国人民解放军军事工程学院副院长任命书原件数字化高清档案，见证党中央对新中国第一所高等军事技术院校的高度重视。",
      watermarkPolicy: "强制动态用户水印",
      uploader: "林志华"
    },
    {
      id: 2,
      code: "HJG-WW-1959-002",
      title: "1959年女科学家刘恩兰带领学生测绘的南海7月海流图",
      typeKey: "relic",
      typeLabel: "文物",
      mediaType: "relic",
      mediaLabel: "文物图录",
      ext: "PDF",
      size: "24.2 MB",
      pages: "4 页高清测绘图",
      year: 1959,
      dateText: "1959年",
      createTime: "2025-01-13",
      views: 3180,
      downloads: 1126,
      recommended: true,
      parseStatus: "已完成",
      hasVisualCover: true,
      cover: "assets/cover-chart.svg",
      author: "刘恩兰等",
      source: "哈军工纪念馆 · 一级文物",
      metaLine: "一级文物 · 质地：纸质 · 尺寸：长108.00 × 宽78.00 cm · 完残程度：基本完整",
      tags: ["一级文物", "科学家精神", "国防科技"],
      summary: "1959年哈军工著名女科学家刘恩兰教授率领学员深入南海实测绘制的海流分布图，为我国早期海洋水文与海军装备研究提供了极为珍贵的一手科考数据。",
      watermarkPolicy: "强制动态用户水印",
      uploader: "林志华"
    },
    {
      id: 3,
      code: "HJG-SJ-1993-002",
      title: "陈赓大将创建哈军工",
      typeKey: "book",
      typeLabel: "书籍",
      mediaType: "book",
      mediaLabel: "电子书籍",
      ext: "PDF",
      size: "42.5 MB",
      pages: "298 页",
      year: 1993,
      dateText: "1993年",
      createTime: "2025-01-13",
      views: 3940,
      downloads: 1420,
      recommended: true,
      parseStatus: "已完成",
      hasVisualCover: true,
      cover: "assets/cover-book.jpg",
      author: "李懋之（第二炮兵）",
      source: "黑龙江人民出版社",
      metaLine: "作者：李懋之 · 单位：第二炮兵 · 出版社：黑龙江人民出版社 · 出版年：1993",
      tags: ["陈赓大将", "建院史料", "校史专著"],
      summary: "由亲历建院工作的老领导李懋之撰写，系统回顾陈赓大将奉命筹建中国人民解放军军事工程学院的决策始末、办学理念与延揽名师的感人史实。",
      watermarkPolicy: "强制动态用户水印",
      uploader: "林志华"
    },
    {
      id: 4,
      code: "HJG-SP-2024-001",
      title: "《藏品有话说》——哈军工纪念馆文物背后的红色记忆（共6集）",
      typeKey: "video",
      typeLabel: "视频",
      mediaType: "video",
      mediaLabel: "视频影像",
      ext: "MP4",
      size: "580 MB",
      duration: "24:18",
      year: 2024,
      dateText: "2024年",
      createTime: "2025-01-13",
      views: 5210,
      downloads: 892,
      recommended: true,
      parseStatus: "已完成",
      hasVisualCover: true,
      cover: "assets/cover-video.svg",
      author: "宣传部 · 哈军工纪念馆",
      source: "哈尔滨工程大学党委宣传部制作",
      metaLine: "形式：系列纪录视频（共6集） · 主题：哈军工主题 · 制作：宣传部/哈军工纪念馆",
      tags: ["思政课堂", "一级文物", "哈军工精神"],
      summary: "依托哈军工纪念馆馆藏珍贵实物，以文物为切口讲述建院训词、第一艘水翼艇木质试验船模、南海海流图等藏品背后的家国情怀与科研攻关故事。",
      watermarkPolicy: "在线浮层水印 / 固定片头角标",
      uploader: "王晓晨"
    },
    {
      id: 5,
      code: "HJG-LW-1992-002",
      title: "陈赓大将与教授",
      typeKey: "paper",
      typeLabel: "论文",
      mediaType: "doc",
      mediaLabel: "文本 PDF",
      ext: "PDF",
      size: "2.4 MB",
      pages: "8 页",
      year: 1992,
      dateText: "1992-06-29",
      createTime: "2025-01-13",
      views: 1940,
      downloads: 785,
      recommended: false,
      parseStatus: "已完成",
      hasVisualCover: false,
      cover: "assets/cover-doc.jpg",
      author: "治中（南京政治学院）",
      source: "《南京政治学院学报》 · 知网",
      metaLine: "作者：治中 · 期刊：南京政治学院学报 · 发表时间：1992-06-29 · 来源：知网",
      tags: ["陈赓大将", "院士名师", "建院史料"],
      summary: "记述陈赓院长在哈军工筹建与教学期间尊重知识、爱惜人才的历史佳话，剖析“老教授办院”传统如何奠定新中国国防科技人才培养高地。",
      watermarkPolicy: "强制动态用户水印",
      uploader: "林志华"
    },
    {
      id: 6,
      code: "HJG-LW-1995-005",
      title: "杨士莪当选中国工程院院士",
      typeKey: "paper",
      typeLabel: "论文",
      mediaType: "doc",
      mediaLabel: "文本 PDF",
      ext: "PDF",
      size: "1.9 MB",
      pages: "5 页",
      year: 1995,
      dateText: "1995-08-15",
      createTime: "2025-01-13",
      views: 2680,
      downloads: 912,
      recommended: false,
      parseStatus: "已完成",
      hasVisualCover: false,
      cover: "assets/cover-doc.jpg",
      author: "逄秀莉（哈尔滨工程大学）",
      source: "《哈尔滨工程大学学报》 · 知网",
      metaLine: "作者：逄秀莉 · 期刊：哈尔滨工程大学学报 · 发表时间：1995-08-15 · 来源：知网",
      tags: ["院士名师", "科学家精神", "国防科技"],
      summary: "回顾中国水声工程学科奠基人杨士莪院士从哈军工时期起步、数十年深耕水声科研与教书育人的学术历程与时代贡献。",
      watermarkPolicy: "强制动态用户水印",
      uploader: "林志华"
    },
    {
      id: 7,
      code: "HJG-BK-2007-004",
      title: "陈赓与哈军工的教授们",
      typeKey: "journal",
      typeLabel: "报刊",
      mediaType: "doc",
      mediaLabel: "文本 PDF",
      ext: "PDF",
      size: "1.6 MB",
      pages: "3 页",
      year: 2007,
      dateText: "2007-06-28",
      createTime: "2025-01-13",
      views: 1520,
      downloads: 540,
      recommended: false,
      parseStatus: "已完成",
      hasVisualCover: false,
      cover: "assets/cover-doc.jpg",
      author: "于廷",
      source: "《人民政协报》 · 超星",
      metaLine: "作者：于廷 · 报刊：人民政协报 · 发表时间：2007-06-28 · 来源：超星",
      tags: ["陈赓大将", "院士名师", "哈军工精神"],
      summary: "刊载于《人民政协报》的文史专题文章，还原陈赓大将礼贤下士、诚邀全国顶尖科学家赴哈尔滨共筑国防名校的往事细节。",
      watermarkPolicy: "强制动态用户水印",
      uploader: "赵明远"
    },
    {
      id: 8,
      code: "HJG-YS-2010-001",
      title: "《揭秘哈军工》大型历史纪录片",
      typeKey: "film",
      typeLabel: "影视作品",
      mediaType: "video",
      mediaLabel: "视频影像",
      ext: "MP4",
      size: "1.24 GB",
      duration: "45:10",
      year: 2010,
      dateText: "2010年",
      createTime: "2025-01-13",
      views: 4390,
      downloads: 830,
      recommended: true,
      parseStatus: "已完成",
      hasVisualCover: true,
      cover: "assets/cover-video.svg",
      author: "中央电视台",
      source: "央视1套播出 · 馆藏数字母带",
      metaLine: "形式：电视纪录片 · 主题：哈军工主题 · 播出平台：央视1套",
      tags: ["哈军工精神", "建院史料", "国防科技"],
      summary: "追寻哈军工历史与精神脉络，系统梳理哈军工对新中国国防现代化与国民经济建设作出的奠基性贡献，收录大量老校友珍贵访谈。",
      watermarkPolicy: "在线浮层水印 / 固定片头角标",
      uploader: "王晓晨"
    },
    {
      id: 9,
      code: "HJG-SJ-2003-006",
      title: "哈军工传（上卷）",
      typeKey: "book",
      typeLabel: "书籍",
      mediaType: "book",
      mediaLabel: "电子书籍",
      ext: "EPUB",
      size: "26.8 MB",
      pages: "412 页",
      year: 2003,
      dateText: "2003年",
      createTime: "2025-01-13",
      views: 3110,
      downloads: 1185,
      recommended: false,
      parseStatus: "已完成",
      hasVisualCover: true,
      cover: "assets/cover-book.jpg",
      author: "滕叙兖",
      source: "湖南科学技术出版社",
      metaLine: "作者：滕叙兖 · 出版社：湖南科学技术出版社 · 出版年：2003",
      tags: ["校史专著", "建院史料", "哈军工精神"],
      summary: "全景式纪实文学与校史力作，曾入选建军80周年重点书目，生动刻画哈军工老一辈拓荒者与莘莘学子报效祖国的峥嵘岁月。",
      watermarkPolicy: "强制动态用户水印",
      uploader: "林志华"
    },
    {
      id: 10,
      code: "HJG-GS-2024-003",
      title: "两老办院——哈军工红色故事汇（选篇）",
      typeKey: "story",
      typeLabel: "红色故事",
      mediaType: "audio",
      mediaLabel: "音频口述",
      ext: "MP3",
      size: "19.4 MB",
      duration: "14:32",
      year: 2024,
      dateText: "2024年",
      createTime: "2025-01-13",
      views: 2260,
      downloads: 648,
      recommended: false,
      parseStatus: "解析中",
      hasVisualCover: true,
      cover: "assets/cover-audio.svg",
      author: "哈军工红色故事汇编委会",
      source: "党委宣传部 · 配套有声朗读与文稿",
      metaLine: "所属专辑：哈军工红色故事汇（共64篇） · 载体：有声音频 + 同步文稿",
      tags: ["思政课堂", "院士名师", "哈军工精神"],
      summary: "讲述建院初期“老干部”与“老教授”精诚合作、共同治校的生动故事，同步收录《临阵换将》《字字珠玑》《雷厉风行》等经典篇章音频。",
      watermarkPolicy: "仅校内在线播放 / 附水印文稿",
      uploader: "赵明远"
    },
    {
      id: 11,
      code: "HJG-DA-1953-001",
      title: "1953年中国人民解放军军事工程学院建院训词原始影印档案",
      typeKey: "archive",
      typeLabel: "档案史料",
      mediaType: "doc",
      mediaLabel: "文本 PDF",
      ext: "PDF",
      size: "12.8 MB",
      pages: "16 页",
      year: 1953,
      dateText: "1953-09-01",
      createTime: "2025-01-13",
      views: 4980,
      downloads: 1840,
      recommended: false,
      parseStatus: "已完成",
      hasVisualCover: false,
      cover: "assets/cover-doc.jpg",
      author: "校档案馆",
      source: "哈尔滨工程大学档案馆全宗",
      metaLine: "全宗号：HJG-1953 · 载体：高清影印 PDF · 形成日期：1953-09-01",
      tags: ["建院史料", "建院训词", "哈军工精神"],
      summary: "完整收录1953年9月1日开学典礼原始档案、建院训词手迹影印件与校史研究室校注说明，是全校新生开学第一课与思政教学的核心原始史料。",
      watermarkPolicy: "强制动态用户水印",
      uploader: "林志华"
    },
    {
      id: 12,
      code: "HJG-CG-2023-001",
      title: "哈军工纪念馆数字展陈导览与历史建筑群（11号/21号/31号楼）志",
      typeKey: "venue",
      typeLabel: "文化场馆",
      mediaType: "doc",
      mediaLabel: "场馆导览",
      ext: "PDF",
      size: "31.5 MB",
      pages: "52 页",
      year: 2023,
      dateText: "2023年",
      createTime: "2025-01-13",
      views: 2870,
      downloads: 720,
      recommended: true,
      parseStatus: "已完成",
      hasVisualCover: true,
      cover: "assets/hero-banner.jpg",
      author: "哈军工纪念馆",
      source: "全国爱国主义教育示范基地 · 首批科学家精神教育基地",
      metaLine: "场馆类别：红色文化场馆 · 建筑年代：1953—1956年 · 导览手册 PDF",
      tags: ["思政课堂", "建院史料", "科学家精神"],
      summary: "系统介绍哈军工纪念馆六大展厅布展脉络与校园红瓦黄墙历史保护建筑群风貌，支持课程思政实地研学路线预约参考与展板图文检索。",
      watermarkPolicy: "强制动态用户水印",
      uploader: "王晓晨"
    },
    {
      id: 13,
      code: "HJG-MT-2023-018",
      title: "新华社专题报道：传承“哈军工”精神，到祖国最需要的地方去",
      typeKey: "media",
      typeLabel: "媒体报道",
      mediaType: "doc",
      mediaLabel: "文本 PDF",
      ext: "DOCX",
      size: "3.2 MB",
      pages: "9 页",
      year: 2023,
      dateText: "2023-09-07",
      createTime: "2025-01-13",
      views: 2340,
      downloads: 615,
      recommended: false,
      parseStatus: "解析失败",
      hasVisualCover: false,
      cover: "assets/cover-doc.jpg",
      author: "新华社 · 光明日报合辑",
      source: "中央主流媒体报道归档库",
      metaLine: "媒体来源：新华社 / 光明日报 · 发布日期：2023-09-07 · 格式：DOCX 统转预览",
      tags: ["哈军工精神", "思政课堂", "国防科技"],
      summary: "汇集2023年建校70周年以来中央主流媒体关于哈尔滨工程大学赓续哈军工血脉、深耕“三海一核”服务国家战略的深度新闻报道。",
      watermarkPolicy: "强制动态用户水印",
      uploader: "王晓晨"
    },
    {
      id: 14,
      code: "HJG-SP-2024-005",
      title: "《博物馆里的思政课》系列教学视频（共4集）",
      typeKey: "video",
      typeLabel: "视频",
      mediaType: "video",
      mediaLabel: "视频影像",
      ext: "MP4",
      size: "410 MB",
      duration: "32:40",
      year: 2024,
      dateText: "2024年",
      createTime: "2025-01-13",
      views: 3120,
      downloads: 690,
      recommended: false,
      parseStatus: "已完成",
      hasVisualCover: true,
      cover: "assets/cover-video.svg",
      author: "马克思主义学院 · 哈军工纪念馆",
      source: "哈尔滨工程大学党委宣传部制作",
      metaLine: "形式：线上思政公开课（共4集） · 主讲：4位思政课教师 · 制作：宣传部",
      tags: ["思政课堂", "哈军工精神", "科学家精神"],
      summary: "由4位思政课教师走进哈军工纪念馆现场授课，结合珍贵文物与历史档案，深入阐释哈军工精神的时代内涵与青年使命。",
      watermarkPolicy: "在线浮层水印 / 固定片头角标",
      uploader: "王晓晨"
    }
  ];

  const HOT_SEARCHES = [
    { keyword: "陈赓大将", count: 1842 },
    { keyword: "建院训词", count: 1526 },
    { keyword: "杨士莪", count: 1290 },
    { keyword: "南海海流图", count: 1148 },
    { keyword: "藏品有话说", count: 964 },
    { keyword: "两老办院", count: 812 },
    { keyword: "一级文物", count: 745 },
    { keyword: "哈军工传", count: 689 }
  ];

  const TAG_GROUPS = [
    { id: 1, name: "哈军工精神", category: "精神谱系", count: 148, desc: "忠诚、坚韧、团结、创新精神传承专题" },
    { id: 2, name: "建院史料",   category: "历史专题", count: 96,  desc: "1953年建院初期批文、训词、人物与建筑史料" },
    { id: 3, name: "陈赓大将",   category: "人物谱系", count: 74,  desc: "首任院长兼政委陈赓大将生平与治校文献" },
    { id: 4, name: "一级文物",   category: "馆藏等级", count: 50,  desc: "哈军工纪念馆定级珍贵文物数字化图录" },
    { id: 5, name: "院士名师",   category: "人物谱系", count: 68,  desc: "杨士莪、刘恩兰等老教授与两院院士事迹" },
    { id: 6, name: "思政课堂",   category: "教学应用", count: 112, desc: "大思政课、开学第一课与博物馆教学素材" },
    { id: 7, name: "国防科技",   category: "学科专题", count: 85,  desc: "三海一核与新中国国防科研攻关史料" },
    { id: 8, name: "科学家精神", category: "精神谱系", count: 61,  desc: "国家首批科学家精神教育基地相关馆藏" },
    { id: 9, name: "校史专著",   category: "载体专题", count: 67,  desc: "哈军工专题出版著作与传记文献" },
    { id: 10, name: "建院训词",  category: "历史专题", count: 29,  desc: "1953年毛泽东主席建院训词相关文献" }
  ];

  const AI_MODELS = [
    {
      id: 1,
      name: "文本向量化主引擎",
      provider: "阿里云百炼 (DashScope)",
      modelType: "EMBEDDING",
      modelName: "text-embedding-v3 (1024维)",
      baseUrl: "https://dashscope.aliyuncs.com/compatible-mode/v1",
      apiKeyMasked: "sk-ba7c••••••••••••92f4",
      isActive: true,
      updateTime: "2026-12-04 10:22"
    },
    {
      id: 2,
      name: "音视频多模态理解",
      provider: "通义千问 VL / Audio",
      modelType: "MULTIMODAL",
      modelName: "qwen2.5-vl-72b-instruct",
      baseUrl: "https://dashscope.aliyuncs.com/compatible-mode/v1",
      apiKeyMasked: "sk-ba7c••••••••••••92f4",
      isActive: true,
      updateTime: "2026-12-01 16:40"
    },
    {
      id: 3,
      name: "校内私有化语音转写",
      provider: "本地部署 (FunASR)",
      modelType: "ASR",
      modelName: "paraformer-zh-timestamp",
      baseUrl: "http://10.12.48.20:10095/v1",
      apiKeyMasked: "local-internal-token-••••",
      isActive: true,
      updateTime: "2026-11-28 09:15"
    },
    {
      id: 4,
      name: "备用文本语义模型",
      provider: "DeepSeek / OpenAI 兼容",
      modelType: "CHAT",
      modelName: "deepseek-chat",
      baseUrl: "https://api.deepseek.com/v1",
      apiKeyMasked: "sk-ds09••••••••••••3c1a",
      isActive: false,
      updateTime: "2026-11-15 14:05"
    }
  ];

  const AUDIT_LOGS = [
    { time: "2026-12-09 14:18:04", user: "张明远 (2023010428)", dept: "船舶工程学院", action: "带水印下载", resource: "1954年毛泽东签发的哈军工副院长任命书.pdf", wmCode: "WM-261209-8841", ip: "10.21.14.82" },
    { time: "2026-12-09 13:55:21", user: "李思齐 (2022040119)", dept: "马克思主义学院", action: "在线预览", resource: "陈赓大将创建哈军工.pdf", wmCode: "WM-261209-8836", ip: "10.21.8.104" },
    { time: "2026-12-09 11:40:12", user: "陈建国 (T1998012)", dept: "党委宣传部", action: "带水印下载", resource: "杨士莪当选中国工程院院士.pdf", wmCode: "WM-261209-8819", ip: "10.10.2.45" },
    { time: "2026-12-09 10:12:47", user: "周语桐 (2024020381)", dept: "水声工程学院", action: "在线播放", resource: "《藏品有话说》（共6集）.mp4", wmCode: "WM-261209-8802", ip: "10.21.33.19" },
    { time: "2026-12-08 17:29:50", user: "林志华 (ADM-004)", dept: "党委宣传部", action: "入库上传", resource: "1959年刘恩兰测绘南海7月海流图.pdf", wmCode: "—", ip: "10.10.2.88" }
  ];

  function createWatermarkDataUrl(lines, options = {}) {
    const width = options.width || 380;
    const height = options.height || 220;
    const color = options.color || "rgba(127, 1, 0, 0.045)";
    const fontSize = options.fontSize || 12;
    const rotate = options.rotate !== undefined ? options.rotate : -22;

    const canvas = document.createElement("canvas");
    canvas.width = width;
    canvas.height = height;
    const ctx = canvas.getContext("2d");
    if (!ctx) return "";

    ctx.clearRect(0, 0, width, height);
    ctx.translate(width / 2, height / 2);
    ctx.rotate((rotate * Math.PI) / 180);
    ctx.fillStyle = color;
    ctx.font = `500 ${fontSize}px "Noto Sans SC", "PingFang SC", "Microsoft YaHei", sans-serif`;
    ctx.textAlign = "center";
    ctx.textBaseline = "middle";

    lines.forEach((line, idx) => {
      const y = (idx - (lines.length - 1) / 2) * (fontSize + 7);
      ctx.fillText(line, 0, y);
    });

    return canvas.toDataURL("image/png");
  }

  function applyWatermark(el, lines, options) {
    if (!el) return;
    const url = createWatermarkDataUrl(lines, options);
    el.style.backgroundImage = `url(${url})`;
  }

  function showToast(title, sub) {
    let stack = document.getElementById("toastStack");
    if (!stack) {
      stack = document.createElement("div");
      stack.id = "toastStack";
      stack.className = "toast-stack";
      document.body.appendChild(stack);
    }
    const toast = document.createElement("div");
    toast.className = "toast";
    toast.innerHTML = `
      <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#c58a1c" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="margin-top:2px;flex-shrink:0">
        <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/>
        <path d="m9 12 2 2 4-4"/>
      </svg>
      <div>
        <div>${title}</div>
        ${sub ? `<span class="toast__sub">${sub}</span>` : ""}
      </div>
    `;
    stack.appendChild(toast);
    setTimeout(() => {
      toast.style.opacity = "0";
      toast.style.transform = "translateY(8px)";
      toast.style.transition = "all 0.22s ease";
      setTimeout(() => toast.remove(), 240);
    }, 3600);
  }

  return {
    CURRENT_USER,
    CATEGORIES,
    RESOURCES,
    HOT_SEARCHES,
    TAG_GROUPS,
    AI_MODELS,
    AUDIT_LOGS,
    applyWatermark,
    showToast
  };
})();

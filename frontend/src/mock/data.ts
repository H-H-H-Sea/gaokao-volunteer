import type {
  University,
  AdmissionRecord,
  Major,
  UniversityMajor,
  EnrollmentPlan,
} from '@/types'

export const DATA_SOURCE = 'MOCK' as const

// ---------------------------------------------------------------------------
// 院校基础数据（模拟数据，dataSource = MOCK）
// ---------------------------------------------------------------------------
export const universities: University[] = [
  { id: 1, code: '10001', name: '清华大学', englishName: 'Tsinghua University', province: '北京', city: '北京', level: '985', type: '综合', nature: '公办', website: 'https://www.tsinghua.edu.cn', description: '清华大学是中国顶尖的综合性研究型大学，以工科见长，覆盖理、工、文、法、经济、管理等学科门类。', tags: ['顶尖名校', '工科强校', '双一流'], dataSource: DATA_SOURCE },
  { id: 2, code: '10002', name: '北京大学', englishName: 'Peking University', province: '北京', city: '北京', level: '985', type: '综合', nature: '公办', website: 'https://www.pku.edu.cn', description: '北京大学是中国著名综合性大学，人文社科与理科实力雄厚，兼具顶尖医学部。', tags: ['顶尖名校', '文理并重', '双一流'], dataSource: DATA_SOURCE },
  { id: 3, code: '10003', name: '复旦大学', englishName: 'Fudan University', province: '上海', city: '上海', level: '985', type: '综合', nature: '公办', website: 'https://www.fudan.edu.cn', description: '复旦大学是坐落于上海的综合性研究型大学，文、理、医、经管学科优势突出。', tags: ['顶尖名校', '综合性大学', '双一流'], dataSource: DATA_SOURCE },
  { id: 4, code: '10004', name: '上海交通大学', englishName: 'Shanghai Jiao Tong University', province: '上海', city: '上海', level: '985', type: '综合', nature: '公办', website: 'https://www.sjtu.edu.cn', description: '上海交通大学以工科和医科见长，综合实力位居全国前列。', tags: ['顶尖名校', '工科强校', '双一流'], dataSource: DATA_SOURCE },
  { id: 5, code: '10005', name: '浙江大学', englishName: 'Zhejiang University', province: '浙江', city: '杭州', level: '985', type: '综合', nature: '公办', website: 'https://www.zju.edu.cn', description: '浙江大学是学科门类最齐全的综合性大学之一，工、农、医、理协调发展。', tags: ['顶尖名校', '学科齐全', '双一流'], dataSource: DATA_SOURCE },
  { id: 6, code: '10006', name: '南京大学', englishName: 'Nanjing University', province: '江苏', city: '南京', level: '985', type: '综合', nature: '公办', website: 'https://www.nju.edu.cn', description: '南京大学以理科、人文学科见长，学风严谨，底蕴深厚。', tags: ['顶尖名校', '文理强校', '双一流'], dataSource: DATA_SOURCE },
  { id: 7, code: '10007', name: '武汉大学', englishName: 'Wuhan University', province: '湖北', city: '武汉', level: '985', type: '综合', nature: '公办', website: 'https://www.whu.edu.cn', description: '武汉大学综合实力强劲，测绘、法学、生命科学等学科享有盛誉。', tags: ['综合名校', '樱花校园', '双一流'], dataSource: DATA_SOURCE },
  { id: 8, code: '10008', name: '华中科技大学', englishName: 'Huazhong University of Science and Technology', province: '湖北', city: '武汉', level: '985', type: '理工', nature: '公办', website: 'https://www.hust.edu.cn', description: '华中科技大学以工科和医科见长，光电、机械、同济医学院实力突出。', tags: ['工科强校', '医科名校', '双一流'], dataSource: DATA_SOURCE },
  { id: 9, code: '10009', name: '上海财经大学', englishName: 'Shanghai University of Finance and Economics', province: '上海', city: '上海', level: '211', type: '财经', nature: '公办', website: 'https://www.sufe.edu.cn', description: '上海财经大学是国内顶尖财经类院校，金融、会计、经济学科实力雄厚。', tags: ['财经名校', '金融强校'], dataSource: DATA_SOURCE },
  { id: 10, code: '10010', name: '中山大学', englishName: 'Sun Yat-sen University', province: '广东', city: '广州', level: '985', type: '综合', nature: '公办', website: 'https://www.sysu.edu.cn', description: '中山大学是华南地区顶尖综合性大学，医学、管理学、理学实力突出。', tags: ['综合名校', '华南龙头', '双一流'], dataSource: DATA_SOURCE },
  { id: 11, code: '10011', name: '电子科技大学', englishName: 'University of Electronic Science and Technology of China', province: '四川', city: '成都', level: '985', type: '理工', nature: '公办', website: 'https://www.uestc.edu.cn', description: '电子科技大学以电子信息科学技术为核心，通信、计算机、电子学科全国领先。', tags: ['电子信息', '工科强校', '双一流'], dataSource: DATA_SOURCE },
  { id: 12, code: '10012', name: '北京邮电大学', englishName: 'Beijing University of Posts and Telecommunications', province: '北京', city: '北京', level: '211', type: '理工', nature: '公办', website: 'https://www.bupt.edu.cn', description: '北京邮电大学是信息通信领域的顶尖高校，通信工程、计算机学科实力强劲。', tags: ['信息通信', '行业名校'], dataSource: DATA_SOURCE },
  { id: 13, code: '10013', name: '四川大学', englishName: 'Sichuan University', province: '四川', city: '成都', level: '985', type: '综合', nature: '公办', website: 'https://www.scu.edu.cn', description: '四川大学是西南地区实力最强的综合性大学，口腔医学全国顶尖。', tags: ['综合名校', '西南龙头', '双一流'], dataSource: DATA_SOURCE },
  { id: 14, code: '10014', name: '重庆邮电大学', englishName: 'Chongqing University of Posts and Telecommunications', province: '重庆', city: '重庆', level: '双一流', type: '理工', nature: '公办', website: 'https://www.cqupt.edu.cn', description: '重庆邮电大学是信息通信领域特色鲜明的高校，通信、计算机学科就业良好。', tags: ['信息通信', '特色强校'], dataSource: DATA_SOURCE },
  { id: 15, code: '10015', name: '中南大学', englishName: 'Central South University', province: '湖南', city: '长沙', level: '985', type: '综合', nature: '公办', website: 'https://www.csu.edu.cn', description: '中南大学材料、冶金、湘雅医学等学科实力强劲，是中南地区重点高校。', tags: ['综合名校', '医科名校', '双一流'], dataSource: DATA_SOURCE },
  { id: 16, code: '10016', name: '重庆大学', englishName: 'Chongqing University', province: '重庆', city: '重庆', level: '985', type: '综合', nature: '公办', website: 'https://www.cqu.edu.cn', description: '重庆大学以工科见长，建筑、电气、机械等学科特色鲜明。', tags: ['综合名校', '工科强校', '双一流'], dataSource: DATA_SOURCE },
  { id: 17, code: '10017', name: '南京邮电大学', englishName: 'Nanjing University of Posts and Telecommunications', province: '江苏', city: '南京', level: '双一流', type: '理工', nature: '公办', website: 'https://www.njupt.edu.cn', description: '南京邮电大学是信息通信领域老牌高校，通信与电子信息就业前景好。', tags: ['信息通信', '特色强校'], dataSource: DATA_SOURCE },
  { id: 18, code: '10018', name: '深圳大学', englishName: 'Shenzhen University', province: '广东', city: '深圳', level: '普通本科', type: '综合', nature: '公办', website: 'https://www.szu.edu.cn', description: '深圳大学依托深圳区位优势发展迅速，计算机、金融等专业就业竞争力强。', tags: ['特区高校', '发展迅速'], dataSource: DATA_SOURCE },
  { id: 19, code: '10019', name: '成都理工大学', englishName: 'Chengdu University of Technology', province: '四川', city: '成都', level: '双一流', type: '理工', nature: '公办', website: 'https://www.cdut.edu.cn', description: '成都理工大学以地质、能源为特色，是四川省属重点建设高校。', tags: ['地质特色', '双一流'], dataSource: DATA_SOURCE },
]

// ---------------------------------------------------------------------------
// 录取数据种子（四川 · 物理类 · 2021/2022/2023 三年）
// ranks: 最低位次；scores: 最低分；counts: 录取人数
// ---------------------------------------------------------------------------
interface RankSeed {
  id: number
  ranks: [number, number, number]
  scores: [number, number, number]
  counts: [number, number, number]
}

const rankSeeds: RankSeed[] = [
  { id: 1, ranks: [135, 128, 140], scores: [700, 702, 703], counts: [40, 38, 42] },
  { id: 2, ranks: [145, 140, 150], scores: [699, 701, 702], counts: [35, 36, 35] },
  { id: 3, ranks: [460, 450, 470], scores: [690, 692, 693], counts: [50, 48, 52] },
  { id: 4, ranks: [520, 505, 530], scores: [688, 690, 691], counts: [55, 53, 58] },
  { id: 5, ranks: [1600, 1550, 1650], scores: [675, 677, 678], counts: [120, 118, 125] },
  { id: 6, ranks: [2000, 1920, 2060], scores: [670, 672, 673], counts: [100, 98, 102] },
  { id: 7, ranks: [4800, 4650, 4900], scores: [645, 647, 648], counts: [260, 255, 268] },
  { id: 8, ranks: [5000, 4850, 5100], scores: [642, 644, 645], counts: [280, 275, 290] },
  { id: 9, ranks: [7500, 7400, 7600], scores: [630, 632, 633], counts: [120, 118, 122] },
  { id: 10, ranks: [8800, 8600, 8950], scores: [618, 620, 621], counts: [300, 295, 305] },
  { id: 11, ranks: [8700, 8500, 8850], scores: [620, 622, 623], counts: [360, 345, 320] },
  { id: 12, ranks: [9100, 8900, 9200], scores: [615, 617, 618], counts: [180, 175, 185] },
  { id: 13, ranks: [10200, 9900, 10400], scores: [605, 607, 608], counts: [420, 415, 435] },
  { id: 14, ranks: [11600, 11300, 11800], scores: [598, 600, 601], counts: [380, 375, 390] },
  { id: 15, ranks: [12500, 12200, 12700], scores: [592, 594, 595], counts: [380, 375, 390] },
  { id: 16, ranks: [14100, 13800, 14300], scores: [585, 587, 588], counts: [400, 395, 410] },
  { id: 17, ranks: [17800, 17000, 18200], scores: [578, 580, 581], counts: [500, 480, 460] },
  { id: 18, ranks: [24500, 23800, 25000], scores: [570, 572, 573], counts: [580, 610, 650] },
  { id: 19, ranks: [33500, 32500, 34000], scores: [558, 560, 561], counts: [800, 780, 820] },
]

const YEARS = [2021, 2022, 2023]

export const admissionRecords: AdmissionRecord[] = rankSeeds.flatMap((s) =>
  YEARS.map((year, i) => ({
    id: s.id * 100 + i,
    universityId: s.id,
    province: '四川',
    year,
    subjectType: '物理类',
    minScore: s.scores[i],
    minRank: s.ranks[i],
    avgScore: s.scores[i] + 5,
    admitCount: s.counts[i],
    dataSource: DATA_SOURCE,
  })),
)

export const enrollmentPlans: EnrollmentPlan[] = rankSeeds.flatMap((s) =>
  YEARS.map((year, i) => ({
    id: s.id * 1000 + i,
    universityId: s.id,
    province: '四川',
    year,
    planCount: s.counts[i],
    dataSource: DATA_SOURCE,
  })),
)

// ---------------------------------------------------------------------------
// 专业基础数据
// ---------------------------------------------------------------------------
export const majors: Major[] = [
  { id: 1, code: '080901', name: '计算机科学与技术', category: '工学', description: '研究计算机系统的设计、开发与应用，就业面广、薪资水平高。', dataSource: DATA_SOURCE },
  { id: 2, code: '080902', name: '软件工程', category: '工学', description: '以软件系统的开发、测试与维护为核心，工程实践性强。', dataSource: DATA_SOURCE },
  { id: 3, code: '080717', name: '人工智能', category: '工学', description: '研究机器学习、计算机视觉、自然语言处理等智能技术。', dataSource: DATA_SOURCE },
  { id: 4, code: '080701', name: '电子信息工程', category: '工学', description: '研究信息的获取、传输与处理，硬件与软件相结合。', dataSource: DATA_SOURCE },
  { id: 5, code: '080703', name: '通信工程', category: '工学', description: '研究通信系统与网络的原理、设计与实现。', dataSource: DATA_SOURCE },
  { id: 6, code: '100201', name: '临床医学', category: '医学', description: '培养从事临床医疗工作的医学专门人才，学制较长。', dataSource: DATA_SOURCE },
  { id: 7, code: '020301', name: '金融学', category: '经济学', description: '研究货币、信用、金融市场与金融机构的运作规律。', dataSource: DATA_SOURCE },
  { id: 8, code: '020101', name: '经济学', category: '经济学', description: '研究资源配置与宏观经济运行的规律。', dataSource: DATA_SOURCE },
  { id: 9, code: '030101', name: '法学', category: '法学', description: '研究法律规范与法律实践，培养法律专门人才。', dataSource: DATA_SOURCE },
  { id: 10, code: '070101', name: '数学与应用数学', category: '理学', description: '研究数学基础理论及其应用，是众多学科的重要基础。', dataSource: DATA_SOURCE },
  { id: 11, code: '070201', name: '物理学', category: '理学', description: '研究物质运动的基本规律，理学核心基础学科。', dataSource: DATA_SOURCE },
  { id: 12, code: '120201', name: '工商管理', category: '管理学', description: '研究企业经营与管理活动，培养综合管理人才。', dataSource: DATA_SOURCE },
  { id: 13, code: '050101', name: '汉语言文学', category: '文学', description: '研究汉语与文学，培养写作与语言文化人才。', dataSource: DATA_SOURCE },
  { id: 14, code: '080201', name: '机械工程', category: '工学', description: '研究机械设计与制造技术，工科基础宽厚。', dataSource: DATA_SOURCE },
  { id: 15, code: '080601', name: '电气工程及其自动化', category: '工学', description: '研究电力系统与电气自动化技术，就业稳定。', dataSource: DATA_SOURCE },
]

// 各院校开设的专业（majorId 列表）
const majorAssignments: Record<number, number[]> = {
  1: [1, 2, 3, 4, 5, 10, 11, 15],
  2: [1, 3, 6, 7, 8, 9, 10, 13],
  3: [1, 2, 3, 7, 8, 9, 10, 11],
  4: [1, 2, 3, 4, 6, 8, 14, 15],
  5: [1, 2, 3, 4, 6, 7, 10, 11, 14],
  6: [1, 2, 3, 7, 8, 9, 10, 11, 13],
  7: [1, 2, 3, 6, 7, 8, 9, 10, 11],
  8: [1, 2, 3, 4, 5, 6, 14, 15],
  9: [7, 8, 12],
  10: [1, 2, 3, 6, 7, 8, 9, 10],
  11: [1, 2, 3, 4, 5, 14, 15],
  12: [1, 2, 3, 4, 5],
  13: [1, 2, 3, 4, 6, 7, 9, 10, 11, 12, 13],
  14: [1, 2, 3, 4, 5],
  15: [1, 2, 3, 4, 6, 7, 9, 12, 14, 15],
  16: [1, 2, 3, 4, 5, 8, 12, 14, 15],
  17: [1, 2, 3, 4, 5],
  18: [1, 2, 3, 7, 8, 9, 12],
  19: [1, 2, 4, 14, 15],
}

export const universityMajors: UniversityMajor[] = Object.entries(majorAssignments).flatMap(
  ([uid, majorIds]) => {
    const seed = rankSeeds.find((s) => s.id === Number(uid))
    const baseScore = seed ? seed.scores[2] : 600
    return majorIds.map((majorId, idx) => ({
      id: Number(uid) * 10000 + majorId,
      universityId: Number(uid),
      majorId,
      minScore: baseScore - 3 - (idx % 4),
      dataSource: DATA_SOURCE,
    }))
  },
)

// 快捷查询辅助函数
export function getUniversity(id: number): University | undefined {
  return universities.find((u) => u.id === id)
}

export function getMajor(id: number): Major | undefined {
  return majors.find((m) => m.id === id)
}

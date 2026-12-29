# -*- coding: utf-8 -*-
"""生成 MySQL 与本地 H2 演示数据库脚本；只写入本项目 sql 和 backend/resources。"""
from pathlib import Path
import random

ROOT = Path(__file__).resolve().parents[1]
PASSWORD = "$2b$10$qzL2mUUVdAvlqQNM5OChsO9i4IIpy6PS4Dm5Al/3KboyN4iPAjm7W"
rng = random.Random(20261231)

def q(value):
    if value is None: return "NULL"
    if isinstance(value, bool): return "1" if value else "0"
    if isinstance(value, (int, float)): return str(value)
    return "'" + str(value).replace("'", "''") + "'"

def inserts(table, columns, rows, mysql=True):
    out = []
    for start in range(0, len(rows), 150):
        part = rows[start:start+150]
        values = ",\n".join("(" + ",".join(q(v) for v in row) + ")" for row in part)
        out.append(f"INSERT INTO {table} ({','.join(columns)}) VALUES\n{values};")
    return "\n".join(out)

TABLES = {
"college": "id BIGINT PRIMARY KEY,code VARCHAR(30) NOT NULL UNIQUE,name VARCHAR(80) NOT NULL",
"major": "id BIGINT PRIMARY KEY,college_id BIGINT NOT NULL,code VARCHAR(30) NOT NULL UNIQUE,name VARCHAR(80) NOT NULL,FOREIGN KEY(college_id) REFERENCES college(id)",
"class_group": "id BIGINT PRIMARY KEY,major_id BIGINT NOT NULL,code VARCHAR(30) NOT NULL UNIQUE,name VARCHAR(80) NOT NULL,grade_year INT NOT NULL,FOREIGN KEY(major_id) REFERENCES major(id)",
"sys_user": "id BIGINT PRIMARY KEY,username VARCHAR(50) NOT NULL UNIQUE,password VARCHAR(100) NOT NULL,real_name VARCHAR(50) NOT NULL,role VARCHAR(20) NOT NULL,status INT DEFAULT 1,phone VARCHAR(30),email VARCHAR(100),avatar VARCHAR(255),created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP",
"teacher": "id BIGINT PRIMARY KEY,user_id BIGINT NOT NULL UNIQUE,teacher_no VARCHAR(30) NOT NULL UNIQUE,title VARCHAR(30),college_id BIGINT NOT NULL,FOREIGN KEY(user_id) REFERENCES sys_user(id) ON DELETE CASCADE,FOREIGN KEY(college_id) REFERENCES college(id)",
"student": "id BIGINT PRIMARY KEY,user_id BIGINT NOT NULL UNIQUE,student_no VARCHAR(30) NOT NULL UNIQUE,gender VARCHAR(10),class_id BIGINT NOT NULL,admission_year INT NOT NULL,FOREIGN KEY(user_id) REFERENCES sys_user(id) ON DELETE CASCADE,FOREIGN KEY(class_id) REFERENCES class_group(id)",
"course": "id BIGINT PRIMARY KEY,course_no VARCHAR(30) NOT NULL UNIQUE,name VARCHAR(100) NOT NULL,credit DECIMAL(4,1) NOT NULL,hours INT NOT NULL,course_type VARCHAR(20) NOT NULL,college_id BIGINT NOT NULL,FOREIGN KEY(college_id) REFERENCES college(id)",
"semester": "id BIGINT PRIMARY KEY,name VARCHAR(50) NOT NULL,start_date DATE NOT NULL,end_date DATE NOT NULL,is_current INT DEFAULT 0",
"teaching_class": "id BIGINT PRIMARY KEY,class_code VARCHAR(50) NOT NULL UNIQUE,course_id BIGINT NOT NULL,teacher_id BIGINT NOT NULL,class_id BIGINT NOT NULL,semester_id BIGINT NOT NULL,capacity INT DEFAULT 80,FOREIGN KEY(course_id) REFERENCES course(id),FOREIGN KEY(teacher_id) REFERENCES teacher(id),FOREIGN KEY(class_id) REFERENCES class_group(id),FOREIGN KEY(semester_id) REFERENCES semester(id)",
"grade_record": "id BIGINT AUTO_INCREMENT PRIMARY KEY,teaching_class_id BIGINT NOT NULL,student_id BIGINT NOT NULL,usual_score DECIMAL(5,1),midterm_score DECIMAL(5,1),final_score DECIMAL(5,1),total_score DECIMAL(5,1),status VARCHAR(20) DEFAULT 'DRAFT',remark VARCHAR(255),created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,UNIQUE(teaching_class_id,student_id),FOREIGN KEY(teaching_class_id) REFERENCES teaching_class(id) ON DELETE CASCADE,FOREIGN KEY(student_id) REFERENCES student(id) ON DELETE CASCADE",
"operation_log": "id BIGINT AUTO_INCREMENT PRIMARY KEY,user_id BIGINT,action VARCHAR(80) NOT NULL,target VARCHAR(100),detail VARCHAR(500),ip VARCHAR(50),created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,FOREIGN KEY(user_id) REFERENCES sys_user(id) ON DELETE SET NULL"
}
ORDER = list(TABLES)

def schema(mysql):
    out = []
    if mysql:
        out += ["CREATE DATABASE IF NOT EXISTS grade_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;", "USE grade_management;", "SET FOREIGN_KEY_CHECKS=0;"]
    for table in reversed(ORDER): out.append(f"DROP TABLE IF EXISTS {table};")
    if mysql: out.append("SET FOREIGN_KEY_CHECKS=1;")
    for table, definition in TABLES.items():
        suffix = " ENGINE=InnoDB DEFAULT CHARSET=utf8mb4" if mysql else ""
        out.append(f"CREATE TABLE {table} ({definition}){suffix};")
    out += ["CREATE INDEX idx_grade_student ON grade_record(student_id);", "CREATE INDEX idx_grade_status ON grade_record(status);", "CREATE INDEX idx_tc_teacher ON teaching_class(teacher_id);", "CREATE INDEX idx_log_time ON operation_log(created_at);"]
    return "\n\n".join(out) + "\n"

colleges = ["信息工程学院","软件学院","数据科学学院","人工智能学院"]
majors = ["软件工程","计算机科学与技术","数据科学与大数据技术","人工智能","网络工程","信息安全","数字媒体技术","物联网工程"]
course_names = ["Java Web应用","数据结构","操作系统","数据库系统原理","计算机网络","软件工程导论","面向对象程序设计","离散数学","计算机组成原理","Python程序设计","Web前端开发","移动应用开发","软件测试技术","软件项目管理","算法设计与分析","Linux系统实践","云计算基础","大数据技术原理","数据采集与清洗","数据可视化","机器学习基础","深度学习导论","人工智能数学基础","自然语言处理","计算机视觉","网络安全基础","密码学基础","信息安全管理","网络攻防实践","物联网导论","嵌入式系统","传感器原理与应用","RFID技术与应用","数字媒体技术导论","计算机图形学","人机交互设计","三维建模基础","高等数学","线性代数","概率论与数理统计","大学英语","大学物理","体育","思想道德与法治","大学生职业发展","创新创业基础","专业认知实习","软件综合实训"]
surnames = "王李张刘陈杨赵黄周吴徐孙胡朱高林何郭马罗梁宋郑谢韩唐冯于董萧程曹袁邓许傅沈曾彭吕苏卢蒋蔡贾丁魏薛叶阎余潘杜戴夏钟汪田任姜范方石姚谭廖邹熊金陆郝孔白崔康毛邱秦江史顾侯邵孟龙万段雷钱汤尹黎易常武乔贺赖龚文"
givens = ["雨桐","子涵","浩然","欣怡","宇轩","梓萱","俊杰","诗涵","嘉怡","明轩","思远","若曦","天佑","静怡","志强","雅婷","文杰","梦琪","家豪","慧敏","博文","佳琪","宇航","晓彤","建国","淑芬","伟东","丽丽","泽宇","紫涵","铭轩","婉婷","晨阳","可欣","志远","语嫣","景行","清越","安然","乐瑶"]
teacher_names = ["陈志远","王建军","李慧敏","张文杰","刘晓燕","杨志华","赵文清","黄文博","周雅静","吴国栋"]
teacher_titles = ["教授","副教授","讲师","讲师","副教授","助教"]

college_rows = [(i+1,f"XY{i+1:02d}",name) for i,name in enumerate(colleges)]
major_rows = [(i+1,i//2+1,f"ZY{i+1:02d}",name) for i,name in enumerate(majors)]
class_rows = []
for i in range(24):
    class_rows.append((i+1,i//3+1,f"BJ{i+1:02d}",f"{majors[i//3][:2]}{2400+i+1}",2024))

users = [(1,"admin",PASSWORD,"林晓岚","ADMIN",1,"13800000001","admin@jxust.edu.cn")]
teachers = []
for i in range(86):
    uid = i+2; no=f"T2024{i+1:03d}"; name=teacher_names[i] if i<len(teacher_names) else surnames[(i*7)%len(surnames)] + givens[(i*11)%len(givens)]
    users.append((uid,no,PASSWORD,name,"TEACHER",1,f"139{i+1:08d}",f"{no.lower()}@jxust.edu.cn"))
    teachers.append((i+1,uid,no,teacher_titles[i%len(teacher_titles)],i%4+1))
students = []
for i in range(960):
    uid=i+88; no=str(2024010101+i); name="苏雨桐" if i==0 else surnames[(i*13+3)%len(surnames)] + givens[(i*17+5)%len(givens)]
    users.append((uid,no,PASSWORD,name,"STUDENT",1,f"137{i+1:08d}",""))
    students.append((i+1,uid,no,"女" if i%2==0 else "男",i//40+1,2024))

courses = [(i+1,f"KC{i+1:03d}",name,[3.0,3.5,4.0,2.5,2.0][i%5],[48,56,64,40,32][i%5],["必修课","选修课","实践课"][i%3],i//12+1) for i,name in enumerate(course_names)]
semesters = [(1,"2024-2025学年第二学期","2025-02-17","2025-07-06",0),(2,"2025-2026学年第一学期","2025-09-01","2026-01-18",0),(3,"2026-2027学年第一学期","2026-09-07","2027-01-24",1)]
tclasses=[]
for i in range(1,97):
    semester = 3 if i<=32 else (2 if i<=64 else 1)
    tclasses.append((i,f"JX{i:03d}-{semester}",(i-1)%48+1,(i-1)%86+1,(i-1)%24+1,semester,90))

bands = [(397,59.0),(869,69.0),(1648,79.0),(2435,89.0),(1491,95.0)]
totals=[]
for count,score in bands: totals += [score]*count
rng.shuffle(totals)
grades=[]; gid=1; pos=0
for tc in tclasses:
    n = 72 if tc[0] <= 24 else 71
    if tc[0]==1: status="DRAFT"
    elif tc[0]==2: status="SUBMITTED"
    elif tc[0]==3: status="APPROVED"
    elif tc[0]==4: status="REJECTED"
    else: status="PUBLISHED"
    for j in range(n):
        # 同一学生可修读多个教学班；按错位取样覆盖全部学生。
        student_id = ((tc[0]-1)*71+j*7) % 960 + 1
        total=totals[pos]; pos+=1
        a=rng.choice([-4,-3,-2,2,3,4]); b=rng.choice([-3,-1,1,3])
        usual=round(total+a,1); mid=round(total+b,1); final=round(total-(a+b)/3,1)
        remark="缓考" if total<60 and j%13==0 else ""
        grades.append((gid,tc[0],student_id,usual,mid,final,total,status,remark)); gid+=1
assert len(grades)==6840

logs=[]
actions=[("登录系统","认证中心","账号登录成功"),("新增学生","学生管理","导入新生基础信息"),("保存成绩","成绩录入","保存教学班成绩草稿"),("提交审核","成绩录入","提交成绩等待管理员审核"),("审核通过","成绩审核","复核成绩比例与完整性"),("发布成绩","成绩审核","成绩已面向学生公开")]
for i in range(30):
    a=actions[i%len(actions)]; logs.append((i+1,1 if i%3==0 else 2,a[0],a[1],a[2],"127.0.0.1"))

def data(mysql):
    out=["USE grade_management;"] if mysql else []
    out.append(inserts("college",["id","code","name"],college_rows))
    out.append(inserts("major",["id","college_id","code","name"],major_rows))
    out.append(inserts("class_group",["id","major_id","code","name","grade_year"],class_rows))
    out.append(inserts("sys_user",["id","username","password","real_name","role","status","phone","email"],users))
    out.append(inserts("teacher",["id","user_id","teacher_no","title","college_id"],teachers))
    out.append(inserts("student",["id","user_id","student_no","gender","class_id","admission_year"],students))
    out.append(inserts("course",["id","course_no","name","credit","hours","course_type","college_id"],courses))
    out.append(inserts("semester",["id","name","start_date","end_date","is_current"],semesters))
    out.append(inserts("teaching_class",["id","class_code","course_id","teacher_id","class_id","semester_id","capacity"],tclasses))
    out.append(inserts("grade_record",["id","teaching_class_id","student_id","usual_score","midterm_score","final_score","total_score","status","remark"],grades))
    out.append(inserts("operation_log",["id","user_id","action","target","detail","ip"],logs))
    return "\n\n".join(out)+"\n"

mysql_schema=schema(True); mysql_data=data(True)
(ROOT/"sql"/"schema.sql").write_text(mysql_schema,encoding="utf-8")
(ROOT/"sql"/"data.sql").write_text(mysql_data,encoding="utf-8")
(ROOT/"sql"/"init.sql").write_text(mysql_schema+"\n"+mysql_data,encoding="utf-8")
(ROOT/"backend"/"src"/"main"/"resources"/"schema-h2.sql").write_text(schema(False),encoding="utf-8")
(ROOT/"backend"/"src"/"main"/"resources"/"data-h2.sql").write_text(data(False),encoding="utf-8")
print(f"Generated {len(users)} users, {len(tclasses)} teaching classes, {len(grades)} grades")

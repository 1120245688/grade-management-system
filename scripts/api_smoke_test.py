# -*- coding: utf-8 -*-
"""仅使用 Python 标准库，对本地系统执行角色权限和成绩全流程测试。"""
import json
import urllib.request
import urllib.error
import urllib.parse

BASE = "http://localhost:8080/api"
results = []

class Response:
    def __init__(self, status, body): self.status_code, self.body = status, body
    def json(self): return json.loads(self.body)

class requests:
    @staticmethod
    def call(method, url, headers=None, json=None, params=None, timeout=20):
        if params: url += ("&" if "?" in url else "?") + urllib.parse.urlencode(params)
        request_headers = dict(headers or {})
        data = None
        if json is not None:
            data = globals()["json"].dumps(json, ensure_ascii=False).encode("utf-8")
            request_headers["Content-Type"] = "application/json;charset=UTF-8"
        req = urllib.request.Request(url, data=data, headers=request_headers, method=method)
        try:
            with urllib.request.urlopen(req, timeout=timeout) as r: return Response(r.status, r.read().decode("utf-8"))
        except urllib.error.HTTPError as e: return Response(e.code, e.read().decode("utf-8"))
    @staticmethod
    def get(url, **kw): return requests.call("GET", url, **kw)
    @staticmethod
    def post(url, **kw): return requests.call("POST", url, **kw)
    @staticmethod
    def put(url, **kw): return requests.call("PUT", url, **kw)

def ok(name, condition=True, detail=""):
    if not condition: raise AssertionError(f"{name}: {detail}\n{getattr(condition, 'body', '')}")
    results.append({"test": name, "result": "PASS", "detail": detail})
    print(f"PASS {name} {detail}")

def login(username):
    r = requests.post(BASE + "/auth/login", json={"username": username, "password": "123456"}, timeout=20)
    body = r.json()
    ok(f"登录 {username}", r.status_code == 200 and body["code"] == 200, body.get("message", ""))
    return body["data"]["token"]

admin = login("admin")
teacher = login("T2024001")
student = login("2024010101")
admin_h = {"Authorization": "Bearer " + admin}
teacher_h = {"Authorization": "Bearer " + teacher}
student_h = {"Authorization": "Bearer " + student}

r = requests.get(BASE + "/health", timeout=10).json()
ok("健康检查", r["data"]["status"] == "UP")
r = requests.get(BASE + "/students", params={"page": 1, "size": 5}, headers=admin_h, timeout=20).json()
ok("管理员学生分页", r["data"]["total"] == 960 and len(r["data"]["records"]) == 5)
r = requests.get(BASE + "/students", headers=student_h, timeout=20)
ok("学生越权拦截", r.status_code == 403, f"HTTP {r.status_code}")
r = requests.get(BASE + "/grades/audit/classes", headers=student_h, timeout=20)
ok("学生审核接口拦截", r.status_code == 403, f"HTTP {r.status_code}")
r = requests.get(BASE + "/grades", params={"page": 1, "size": 5, "keyword": "苏", "semesterId": 3, "status": "PUBLISHED"}, headers=admin_h, timeout=20).json()
ok("成绩分页组合筛选", r["code"] == 200 and r["data"]["total"] > 0 and len(r["data"]["records"]) <= 5 and all(x["status"] == "PUBLISHED" and x["semesterName"] == "2026-2027学年第一学期" and "苏" in x["studentName"] for x in r["data"]["records"]), f"筛选返回 {r['data']['total']} 条")
r = requests.get(BASE + "/classes", params={"page": 1, "size": 100}, headers=teacher_h, timeout=20).json()
classes = r["data"]["records"]
current = next(x for x in classes if x["classCode"] == "JX001-3")
class_id = current["id"]
ok("教师本人教学班", len(classes) >= 1 and current["teacherId"] == 1, f"教学班 {class_id}")
r = requests.get(BASE + f"/grades/class/{class_id}", headers=teacher_h, timeout=20).json()
rows = r["data"]
ok("读取班级成绩", len(rows) == 72, f"{len(rows)} 人")
first = dict(rows[0])
first["usualScore"] = min(100, float(first["usualScore"]) + 1)
payload = {"teachingClassId": class_id, "grades": [{k: x.get(k) for k in ["id", "usualScore", "midtermScore", "finalScore", "remark"]} for x in [first]]}
r = requests.put(BASE + "/grades/batch", headers=teacher_h, json=payload, timeout=20).json()
ok("保存成绩草稿", r["code"] == 200, r.get("message", ""))
r = requests.get(BASE + f"/grades/class/{class_id}", headers=teacher_h, timeout=20).json()["data"][0]
expected = round(float(first["usualScore"]) * .2 + float(first["midtermScore"]) * .2 + float(first["finalScore"]) * .6, 1)
ok("总评比例计算", abs(float(r["totalScore"]) - expected) < .11, f"总评 {r['totalScore']}")
r = requests.post(BASE + f"/grades/batch/{class_id}/submit", headers=teacher_h, timeout=20).json()
ok("提交审核", r["code"] == 200)
r = requests.put(BASE + "/grades/batch", headers=teacher_h, json=payload, timeout=20)
ok("提交后禁止教师修改", r.status_code == 400, f"HTTP {r.status_code}")
r = requests.post(BASE + f"/grades/audit/{class_id}?approve=true", headers=admin_h, timeout=20).json()
ok("管理员审核通过", r["code"] == 200)
r = requests.post(BASE + f"/grades/publish/{class_id}", headers=admin_h, timeout=20).json()
ok("管理员发布成绩", r["code"] == 200)
r = requests.get(BASE + "/grades/my", params={"page": 1, "size": 100}, headers=student_h, timeout=20).json()
ok("学生查询已发布成绩", any(x["teachingClassId"] == class_id for x in r["data"]["records"]), f"返回 {r['data']['total']} 条")
r = requests.get(BASE + "/stats", headers=admin_h, timeout=20).json()
ok("统计分析", float(r["data"]["summary"]["averageScore"]) > 0 and len(r["data"]["distribution"]) == 5, f"平均分 {r['data']['summary']['averageScore']}")
r = requests.get(BASE + "/logs", params={"page": 1, "size": 10}, headers=admin_h, timeout=20).json()
ok("操作日志", r["data"]["total"] >= 6, f"日志 {r['data']['total']} 条")
print("\n" + json.dumps({"passed": len(results), "failed": 0, "results": results}, ensure_ascii=False, indent=2))

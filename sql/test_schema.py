import sqlite3
from pathlib import Path
db=sqlite3.connect(":memory:")
db.executescript(Path(__file__).with_name("schema.sql").read_text(encoding="utf8"))
db.executescript("""
INSERT INTO insured VALUES(1,'Тест');
INSERT INTO contract VALUES(1,'A','2025-01-01','2025-12-31');
INSERT INTO claim VALUES(1,1,1,'ВУТ','app','2025-03-01','new');
INSERT INTO document VALUES(1,1,'листок','demo',NULL);
""")
bad=[
    "INSERT INTO contract VALUES(2,'B','2025-12-01','2025-01-01')",
    "INSERT INTO contract VALUES(2,'A','2025-01-01','2025-12-01')",
    "UPDATE claim SET event_type='OTHER'",
    "UPDATE claim SET insured_id=2",
    "UPDATE claim SET received_date='2025-02-31'",
    "UPDATE claim SET received_date='bad'",
    "INSERT INTO sick_period VALUES(1,1,'2025-03-05','2025-03-01')",
    "INSERT INTO result(claim_id,needs_review) VALUES(1,2)",
    "INSERT INTO decision VALUES(1,'отказ',100,'test','new')"]
for query in bad:
    try:
        db.execute(query)
    except sqlite3.IntegrityError:
        continue
    raise AssertionError(query)
print("SQLite OK:",len(bad))

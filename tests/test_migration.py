"""Test exact SQL statements against a copy of a v1 history schema (host SQLite)."""
import sqlite3,pathlib,re
source=(pathlib.Path(__file__).resolve().parents[1]/"app/src/main/java/id/dot/pulse/History.java").read_text()
create=re.search(r'd.execSQL\("(CREATE TABLE samples [^"]+)"\)',source).group(1)
alter=re.search(r'd.execSQL\("(ALTER TABLE samples [^"]+)"\)',source).group(1)
v1="CREATE TABLE samples (t INTEGER PRIMARY KEY, level REAL, temp REAL, current REAL, volt REAL, power REAL, status INTEGER, thermal INTEGER)"
d=sqlite3.connect(":memory:");d.execute(v1);d.execute("INSERT INTO samples VALUES(123456,62,34.1,-350,4,-1.4,3,0)")
d.execute(alter);row=d.execute("SELECT * FROM samples").fetchone();assert row==(123456,62.,34.1,-350.,4.,-1.4,3,0,30000),row
d.execute("INSERT INTO samples VALUES(123457,63,34.2,500,4,2,2,0,5000)")
assert d.execute("SELECT count(*) FROM samples").fetchone()==(2,)
fresh=sqlite3.connect(":memory:");fresh.execute(create);assert [r[1] for r in fresh.execute("PRAGMA table_info(samples)")][-1]=="expected_ms"
print("PASS: v1→v2 schema preserves all prior fields/row, new interval recorded; fresh create")

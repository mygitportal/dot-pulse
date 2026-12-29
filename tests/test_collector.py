"""Host-only mocked collector integration: no connected device or real ADB required."""
import tempfile, subprocess, pathlib, os, json, base64
root=pathlib.Path(__file__).resolve().parents[1]
with tempfile.TemporaryDirectory() as td:
 d=pathlib.Path(td); log=d/"packets.jsonl"
 def sh(name,content):
  p=d/name;p.write_text("#!/bin/sh\n"+content+"\n");p.chmod(0o755)
 sh("id","echo 2000")
 sh("sleep",":")
 sh("dumpsys","cat <<'DUMP'\n  Estimated power use (mAh):\n    Capacity: 6500\n    UID u0a12: 3.5 (cpu=1)\n    UID u0a13: 1.5\n  Other heading\n    UID u0a99: 999\nDUMP")
 sh("cmd","printf 'package:com.a uid:10012\\npackage:com.b uid:10013\\n'")
 a=d/"am";a.write_text("#!/usr/bin/env python3\n"+"""
import os,sys,json,base64,pathlib
p=pathlib.Path(os.environ['PULSE_PACKET_LOG'])
args=sys.argv[1:];k=args[args.index('kind')+1];s=args[args.index('session')+1];raw=base64.b64decode(args[args.index('payload')+1]).decode()
old=p.read_text().splitlines() if p.exists() else []
with p.open('a') as f: f.write(json.dumps([k,s,raw])+'\\n')
print('Broadcast completed: result='+('203' if not old else ('202' if k=='usage' else '204')))
""");a.chmod(0o755)
 env=os.environ.copy();env['PATH']=str(d)+':'+env['PATH'];env['PULSE_PACKET_LOG']=str(log)
 r=subprocess.run(["sh",str(root/"adb-tools/dotpulse-adb.sh"),"A1B2C3D4E5F6"],env=env,timeout=15,capture_output=True,text=True)
 assert r.returncode==0,r.stderr+r.stdout
 rows=[json.loads(s) for s in log.read_text().splitlines()]
 assert [r[0] for r in rows]==["input","usage","input"], rows
 assert all(r[1]=="A1B2C3D4E5F6" for r in rows)
 payload=rows[1][2]
 assert "UID u0a12: 3.5" in payload and "UID u0a13: 1.5" in payload and "u0a99" not in payload
 assert "---PACKAGES---" in payload and "package:com.a uid:10012" in payload
 print("PASS: mock ADB heartbeat, on-demand usage, bounded section, UID mapping, stop acknowledgement")

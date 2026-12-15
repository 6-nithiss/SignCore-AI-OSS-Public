#!/usr/bin/env python3
"""Conservative source-export check; not a substitute for a full secret scanner."""
from pathlib import Path
import hashlib, re, sys
root=Path(__file__).resolve().parents[1]
allowed=set((root/'EXPORT_ALLOWLIST.txt').read_text().splitlines())
# The allowlist itself must be included. Verify both tracked and untracked source
# in the clean export. Build products are deliberately not silently ignored.
actual=set()
findings=[]
patterns=[r'-----BEGIN (?:RSA |EC |OPENSSH |DSA |ENCRYPTED )?PRIVATE KEY-----',r'gh[pousr]_[A-Za-z0-9]{30,}',r'hf_[A-Za-z0-9]{30,}',r'github_pat_[A-Za-z0-9_]{40,}',r'AKIA[A-Z0-9]{16}',r'sk-[A-Za-z0-9_-]{30,}',r'AIza[A-Za-z0-9_-]{35}']
for p in root.rglob('*'):
    if '.git' in p.relative_to(root).parts:continue
    if p.is_symlink():findings.append('symlink '+str(p.relative_to(root)));continue
    if not p.is_file():continue
    rel=p.relative_to(root).as_posix();actual.add(rel)
    if p.suffix.lower() in {'.apk','.aab','.task','.onnx','.pt','.pth','.npz','.npy','.tflite','.jks','.keystore','.pem','.key','.zip','.mp4','.csv'}:findings.append('blocked file '+rel)
    if p.suffix.lower()=='.png':
        if rel!='docs/screenshots/motion-lab.png' or not p.read_bytes().startswith(b'\x89PNG\r\n\x1a\n'):findings.append('unapproved image '+rel)
        continue
    try:txt=p.read_text(encoding='utf-8')
    except UnicodeError:findings.append('unexpected binary '+rel);continue
    if any(re.search(pat,txt) for pat in patterns):findings.append('credential pattern '+rel)
    if re.search(r'/workspaces/\.signcore-data|private-research-bundle\.zip|research/native-228-v1',txt):
        # Rules themselves are not private source references.
        if rel!='scripts/check-export.py':findings.append('private project reference '+rel)
findings += ['unlisted '+x for x in sorted(actual-allowed)] + ['missing '+x for x in sorted(allowed-actual)]
if findings:
    print('\n'.join(findings));sys.exit(1)
print(f'EXPORT_CHECK_PASS files={len(actual)}; limited credential-pattern check, not full audit')

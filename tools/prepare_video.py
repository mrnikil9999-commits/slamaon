"""Build the in-JAR seamless video pack. Requires Python and ffmpeg at build time only.
Usage: python tools/prepare_video.py /path/to/source.mp4
"""
import subprocess,pathlib,json,sys,zipfile,hashlib,shutil,tempfile
root=pathlib.Path(__file__).resolve().parents[1]
video=pathlib.Path(sys.argv[1]).resolve();out=root/'src/main/resources/assets/slamaon/video';out.mkdir(parents=True,exist_ok=True)
info=json.loads(subprocess.check_output(['ffprobe','-v','error','-show_entries','format=duration','-of','json',str(video)]))
duration=float(info['format']['duration']);fade=min(.8,duration/4);offset=duration-2*fade
with tempfile.TemporaryDirectory(prefix='menusalamon-') as tmp:
 tmp=pathlib.Path(tmp)
 filters=f'[0:v]fps=30,scale=1600:1000:flags=lanczos,unsharp=5:5:0.25:3:3:0,format=yuv420p,split=2[a][b];[a]trim=start={fade},setpts=PTS-STARTPTS,settb=AVTB,fps=30[body];[b]trim=end={fade},setpts=PTS-STARTPTS,settb=AVTB,fps=30[head];[body][head]xfade=transition=fade:duration={fade}:offset={offset}[loop]'
 subprocess.run(['ffmpeg','-hide_banner','-loglevel','warning','-filter_complex_threads','1','-i',str(video),'-filter_complex',filters,'-map','[loop]','-an','-q:v','4','-start_number','0',str(tmp/'%05d.jpg')],check=True)
 frames=sorted(tmp.glob('*.jpg'));assert frames
 pack=tmp/'background.zip'
 with zipfile.ZipFile(pack,'w',compression=zipfile.ZIP_STORED) as z:
  for frame in frames:z.write(frame,'frames/'+frame.name)
 digest=hashlib.sha256(pack.read_bytes()).hexdigest()
 for old in out.glob('part-*.bin'):old.unlink()
 parts=[]
 with pack.open('rb') as f:
  for i in range(256):
   chunk=f.read(3*1024*1024)
   if not chunk:break
   name=f'part-{i:03}.bin';(out/name).write_bytes(chunk);parts.append(name)
  assert not f.read(1),'Too many video parts'
 manifest=dict(width=1600,height=1000,fps=30,count=len(frames),sha256=digest,parts=parts)
 (out/'manifest.json').write_text(json.dumps(manifest,indent=2))
 subprocess.run(['ffmpeg','-v','error','-i',str(frames[0]),'-frames:v','1','-y',str(root/'src/main/resources/assets/slamaon/textures/gui/sakura.png')],check=True)
 print(json.dumps(dict(frames=len(frames),seconds=len(frames)/30,pack_bytes=pack.stat().st_size,parts=len(parts),sha256=digest)),flush=True)

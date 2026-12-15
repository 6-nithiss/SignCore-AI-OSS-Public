'use strict';
// Independent, dependency-free demo implementation of the documented geometric metric.
const MotionDemo=(()=>{
 const points=(w,b)=>{const a=[.30+.35*w,.78];for(let f=0;f<5;f++)for(let j=0;j<4;j++){a.push(a[0]+(f-2)*.048*(1+j*.12),a[1]-.08*(j+1)-(f===0||f===4?0:.04)+b*.016*j*j);}return a;};
 const palm=p=>[5,9,13,17].reduce((s,i)=>s+Math.hypot(p[2*i]-p[0],p[2*i+1]-p[1]),0)/4;
 function validate(a){if(a.length<8||a.length>120)throw Error('Need 8–120 samples');let prev=-1;for(const s of a){if(!Number.isFinite(s.t)||s.t<0||s.t<=prev||(prev>=0&&s.t-prev>500)||s.p.length!==42||s.p.some(x=>!Number.isFinite(x)||Math.abs(x)>4)||palm(s.p)<.015)throw Error('Invalid sample');prev=s.t;}if(a.at(-1).t-a[0].t<400)throw Error('Motion too short');}
 function interp(a,t){let j=1;while(j<a.length-1&&a[j].t<t)j++;const l=a[j-1],r=a[j],w=Math.max(0,Math.min(1,(t-l.t)/(r.t-l.t)));return l.p.map((p,i)=>p*(1-w)+r.p[i]*w);}
 function compare(a,b){validate(a);validate(b);let shape=0,movement=0;const rs=palm(a[0].p),bs=palm(b[0].p);for(let i=0;i<24;i++){const u=i/23,x=interp(a,a[0].t+u*(a.at(-1).t-a[0].t)),y=interp(b,b[0].t+u*(b.at(-1).t-b[0].t)),px=palm(x),py=palm(y);if(px<.015||py<.015)throw Error('Hand too small');for(let j=1;j<21;j++)shape+=Math.hypot((x[j*2]-x[0])/px-(y[j*2]-y[0])/py,(x[j*2+1]-x[1])/px-(y[j*2+1]-y[1])/py);movement+=Math.hypot((x[0]-a[0].p[0])/rs-(y[0]-b[0].p[0])/bs,(x[1]-a[0].p[1])/rs-(y[1]-b[0].p[1])/bs);}return{shape:shape/480,movement:movement/24};}
 const fixture=(reverse=false,bend=0)=>Array.from({length:21},(_,i)=>({t:i*100,p:points(reverse?1-i/20:i/20,bend)}));
 return{points,compare,fixture};
})();
if(typeof module!=='undefined')module.exports=MotionDemo;

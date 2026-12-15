'use strict';
const assert=require('node:assert/strict'),m=require('../examples/motion.js');
const a=m.fixture();assert.deepEqual(m.compare(a,a),{shape:0,movement:0});assert(m.compare(a,m.fixture(true)).movement>0);assert(m.compare(a,m.fixture(false,.5)).shape>0);assert.throws(()=>m.compare(a,a.slice(0,2)));assert.throws(()=>m.compare(a,a.map((x,i)=>({...x,t:i*600}))));console.log('PASS: 5 browser-core assertions');

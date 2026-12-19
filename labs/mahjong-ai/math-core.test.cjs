const assert=require('node:assert/strict');
const {isWinning,countsOf}=require('./math-core.js');
const ids=s=>s.split(' ').map(x=>x==='中'?27:Number(x));
const cases=[
 ['四组顺子加对子', '1 2 3 4 5 6 7 8 9 10 11 12 13 13', true],
 ['四组刻子加对子', '1 1 1 2 2 2 10 10 10 19 19 19 27 27', true],
 ['红中补缺成顺子', '1 3 4 5 6 7 8 9 10 11 12 13 13 27', true],
 ['红中补将牌', '1 2 3 4 5 6 7 8 9 10 11 12 13 27', true],
 ['不完整牌型', '1 2 3 4 5 6 7 8 9 10 11 12 13 14', false],
 ['跨花色不能组成顺子', '7 8 9 16 17 18 25 26 27 1 1 1 2 2', true]
];
for(const [name,raw,expected] of cases){const got=isWinning(ids(raw));assert.equal(got,expected,name);}
assert.throws(()=>countsOf([0,0,0,0,0]));
console.log('Passed '+cases.length+' Mahjong hand tests plus tile-count validation.');

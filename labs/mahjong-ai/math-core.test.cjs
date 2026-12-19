const assert=require('node:assert/strict');
const {isWinning,countsOf,waits}=require('./math-core.js');
const RED=27;
const hand=(...ids)=>ids;
const cases=[
 ['四组顺子加一对',hand(0,1,2,3,4,5,9,10,11,18,19,20,8,8),0,true],
 ['四组刻子加一对',hand(0,0,0,9,9,9,18,18,18,1,1,1,26,26),0,true],
 ['红中补顺子中间牌',hand(0,2,3,4,5,9,10,11,18,19,20,8,8,RED),0,true],
 ['红中补顺子边缘牌',hand(1,2,3,4,5,9,10,11,18,19,20,8,8,RED),0,true],
 ['红中补将牌',hand(0,1,2,3,4,5,9,10,11,18,19,20,8,RED),0,true],
 ['两张红中组成将牌',hand(0,1,2,3,4,5,9,10,11,18,19,20,RED,RED),0,true],
 ['两张红中补刻子',hand(0,RED,RED,3,4,5,9,10,11,18,19,20,8,8),0,true],
 ['三张红中独立组成一组',hand(0,1,2,3,4,5,9,10,11,8,8,RED,RED,RED),0,true],
 ['四张红中分别补将与面子',hand(0,1,2,9,10,11,18,19,20,8,RED,RED,RED,RED),0,true],
 ['红中不能跨花色凑顺子',hand(7,8,9,16,17,18,25,26,0,0,0,1,1,RED),0,false],
 ['少一张牌不能胡',hand(0,1,2,3,4,5,9,10,11,18,19,20,8),0,false],
 ['多一张牌不能胡',hand(0,1,2,3,4,5,9,10,11,18,19,20,8,8,7),0,false],
 ['一组自家副露后其余三组加将',hand(0,1,2,9,10,11,18,19,20,8,8),1,true],
 ['两组副露后其余两组加将',hand(0,1,2,9,10,11,8,8),2,true],
 ['四组副露后只需一对',hand(8,8),4,true],
 ['非法副露数量',hand(8,8),5,false]
];
for(const [name,ids,exposed,expected] of cases)assert.equal(isWinning(ids,exposed),expected,name);
assert.throws(()=>countsOf([0,0,0,0,0]),/more than four/);
assert.throws(()=>countsOf([28]),/invalid tile/);
assert.equal(isWinning(hand(0,1,2,3,4,5,9,10,11,18,19,20,8,8),-1),false);
const waitResult=waits(hand(0,1,2,3,4,5,9,10,11,18,19,20,8),Array(28).fill(4),0);
assert.ok(waitResult.some(x=>x.id===8),'expected pair wait');
assert.throws(()=>waits(hand(0),Array(27).fill(4),0),/remainingCounts/);
assert.throws(()=>waits(hand(0),Array(28).fill(5),0),/remainingCounts/);
console.log('Passed '+cases.length+' hand-shape cases plus tile validation and waits.');

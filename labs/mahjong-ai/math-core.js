// Pure Mahjong math core: 27 suited tiles + 4 red-center wildcards.
(function(root){
'use strict';
const TILE_COUNT=28, RED=27, TOTAL_TILES=112;
function countsOf(ids){
 if(!Array.isArray(ids))throw new Error('tiles must be an array');
 const c=Array(TILE_COUNT).fill(0);
 for(const id of ids){
  if(!Number.isInteger(id)||id<0||id>=TILE_COUNT)throw new Error('invalid tile id');
  c[id]++;
  if(c[id]>4)throw new Error('more than four copies of a tile');
 }
 return c;
}
function canMeld(counts,jokers,groups,memo){
 if(groups===0)return counts.every(x=>x===0)&&jokers===0;
 const key=counts.join(',')+'|'+jokers+'|'+groups;
 if(memo.has(key))return memo.get(key);
 const i=counts.findIndex(x=>x>0);
 if(i<0){
  const ok=jokers===groups*3;
  memo.set(key,ok);
  return ok;
 }
 // The first remaining natural tile must be consumed by this meld.
 // Try every legal natural/joker split for a triplet.
 for(let naturalUsed=1;naturalUsed<=Math.min(3,counts[i]);naturalUsed++){
  const jokerUsed=3-naturalUsed;
  if(jokerUsed>jokers)continue;
  const next=counts.slice();
  next[i]-=naturalUsed;
  if(canMeld(next,jokers-jokerUsed,groups-1,memo)){memo.set(key,true);return true;}
 }
 // Try every suited sequence containing the first natural tile.
 // Other sequence positions may use either a natural tile or a wildcard.
 const suitStart=Math.floor(i/9)*9,rank=i%9;
 for(let start=Math.max(0,rank-2);start<=Math.min(6,rank);start++){
  const positions=[suitStart+start,suitStart+start+1,suitStart+start+2];
  const firstPos=positions.indexOf(i);
  for(let mask=0;mask<8;mask++){
   if(!(mask&(1<<firstPos)))continue; // i must be used naturally
   let naturalUsed=0;
   const next=counts.slice();
   let valid=true;
   for(let bit=0;bit<3;bit++){
    if(mask&(1<<bit)){
     const p=positions[bit];
     if(next[p]===0){valid=false;break;}
     next[p]--;
     naturalUsed++;
    }
   }
   if(!valid)continue;
   const jokerUsed=3-naturalUsed;
   if(jokerUsed<=jokers&&canMeld(next,jokers-jokerUsed,groups-1,memo)){memo.set(key,true);return true;}
  }
 }
 memo.set(key,false);
 return false;
}
function isWinning(ids,exposedMelds=0){
 if(!Number.isInteger(exposedMelds)||exposedMelds<0||exposedMelds>4)return false;
 const c=countsOf(ids),groups=4-exposedMelds;
 if(ids.length!==groups*3+2)return false;
 const jokers=c[RED],natural=c.slice(0,27);
 // Enumerate every possible pair: natural pair, natural + wildcard, or two wildcards.
 for(let i=0;i<27;i++){
  if(natural[i]>=2){
   const a=natural.slice();a[i]-=2;
   if(canMeld(a,jokers,groups,new Map()))return true;
  }
  if(natural[i]>=1&&jokers>=1){
   const a=natural.slice();a[i]--;
   if(canMeld(a,jokers-1,groups,new Map()))return true;
  }
 }
 if(jokers>=2&&canMeld(natural,jokers-2,groups,new Map()))return true;
 return false;
}
function waits(ids,remainingCounts,exposedMelds=0){
 const c=countsOf(ids);
 if(!Array.isArray(remainingCounts)||remainingCounts.length!==TILE_COUNT||
    remainingCounts.some(n=>!Number.isInteger(n)||n<0||n>4)){
  throw new Error('remainingCounts must contain 28 integers from 0 to 4');
 }
 const out=[];
 for(let id=0;id<TILE_COUNT;id++){
  if(remainingCounts[id]<=0||c[id]>=4)continue;
  c[id]++;
  if(isWinning(c.flatMap((n,t)=>Array(n).fill(t)),exposedMelds))out.push({id,left:remainingCounts[id]});
  c[id]--;
 }
 return out;
}
const api={TILE_COUNT,RED,TOTAL_TILES,countsOf,isWinning,waits};
if(typeof module!=='undefined'&&module.exports)module.exports=api;
root.MahjongMath=api;
})(typeof globalThis!=='undefined'?globalThis:this);

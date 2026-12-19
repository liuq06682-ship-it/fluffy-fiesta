// Pure Mahjong math core: 27 suited tiles + 4 red-center wildcards.
(function(root){
'use strict';
const TILE_COUNT=28, RED=27, TOTAL_TILES=112;
function countsOf(ids){const c=Array(TILE_COUNT).fill(0);for(const id of ids){if(!Number.isInteger(id)||id<0||id>=TILE_COUNT)throw new Error('invalid tile id');c[id]++;if(c[id]>4)throw new Error('more than four copies of a tile');}return c;}
function canMeld(counts,jokers,groups,memo){
 if(groups===0)return counts.every(x=>x===0)&&jokers===0;
 const key=counts.join(',')+'|'+jokers+'|'+groups;if(memo.has(key))return memo.get(key);
 const i=counts.findIndex(x=>x>0);
 if(i<0){const ok=jokers===groups*3;memo.set(key,ok);return ok;}
 // A meld containing the first remaining natural tile can be a triplet.
 const trip=counts.slice(),use=Math.min(3,trip[i]),missing=3-use;
 if(missing<=jokers){trip[i]-=use;if(canMeld(trip,jokers-missing,groups-1,memo)){memo.set(key,true);return true;}}
 // Or a suited sequence. Enumerate all sequences containing this tile,
 // including cases where one or two lower ranks are supplied by wildcards.
 const suitStart=Math.floor(i/9)*9,rank=i%9;
 for(let start=Math.max(0,rank-2);start<=Math.min(6,rank);start++){
  const seq=counts.slice(),positions=[suitStart+start,suitStart+start+1,suitStart+start+2];let missingSeq=0;
  for(const p of positions){if(seq[p]>0)seq[p]--;else missingSeq++;}
  if(missingSeq<=jokers&&canMeld(seq,jokers-missingSeq,groups-1,memo)){memo.set(key,true);return true;}
 }
 memo.set(key,false);return false;
}
function isWinning(ids,exposedMelds=0){
 if(!Number.isInteger(exposedMelds)||exposedMelds<0||exposedMelds>4)return false;
 const c=countsOf(ids),groups=4-exposedMelds;
 if(ids.length!==groups*3+2)return false;
 const jokers=c[RED],natural=c.slice(0,27);
 for(let i=0;i<27;i++){
  if(natural[i]>=2){const a=natural.slice();a[i]-=2;if(canMeld(a,jokers,groups,new Map()))return true;}
  if(natural[i]>=1&&jokers>=1){const a=natural.slice();a[i]--;if(canMeld(a,jokers-1,groups,new Map()))return true;}
 }
 if(jokers>=2&&canMeld(natural,jokers-2,groups,new Map()))return true;
 return false;
}
function waits(ids,remainingCounts,exposedMelds=0){
 const c=countsOf(ids),out=[];
 for(let id=0;id<TILE_COUNT;id++){if(remainingCounts[id]<=0)continue;c[id]++;if(isWinning(c.flatMap((n,t)=>Array(n).fill(t)),exposedMelds))out.push({id,left:remainingCounts[id]});c[id]--;}
 return out;
}
const api={TILE_COUNT,RED,TOTAL_TILES,countsOf,isWinning,waits};
if(typeof module!=='undefined'&&module.exports)module.exports=api;root.MahjongMath=api;
})(typeof globalThis!=='undefined'?globalThis:this);

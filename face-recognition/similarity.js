/**
 * Human Person Similarity test for NodeJS
 */

 const log = require('@vladmandic/pilogger');
 const fs = require('fs');
 const process = require('process');
 
 // eslint-disable-next-line import/no-extraneous-dependencies, no-unused-vars, @typescript-eslint/no-unused-vars
 const tf = require('@tensorflow/tfjs-node'); // in nodejs environments tfjs-node is required to be loaded before human
 const Human = require('@vladmandic/human'); // use this when human is installed as module (majority of use cases)
 //const Human = require('../../dist/human.node.js'); // use this when using human in dev mode
 
 let human = null;
 const myConfig = {
   modelBasePath: 'file://models/',
   debug: false,
   //face: { emotion: { enabled: false } },
   body: { enabled: false },
   hand: { enabled: false },
   gesture: { enabled: false },
   face: {
     emotion: { enabled: true },
     enabled: true,
     detector: { rotation: true, return: true },
     mesh: { enabled: true },
     description: { enabled: true },
   },
 };
 
 const stat = {	
     max: function(array) {
         return Math.max.apply(null, array);
     },
     min: function(array) {
         return Math.min.apply(null, array);
     },	
     sum: function(array) {
         var num = 0;
         for (var i = 0, l = array.length; i < l; i++) num += array[i];
         return num;
     },	
     mean: function(array) {
         return stat.sum(array) / array.length;
     },	
     variance: function(array) {
         var mean = stat.mean(array);
         return stat.mean(array.map(function(num) {
             return Math.pow(num - mean, 2);
         }));
     },	
 };
 
 async function init() {
   human = new Human.Human(myConfig);
 
   await human.tf.ready();
   //log.info('Human:', human.version);
   await human.load();
   const loaded = Object.keys(human.models).filter((a) => human.models[a]);
   //log.info('Loaded:', loaded);
   //log.info('Memory state:', human.tf.engine().memory());
 }
 
 function distance(descriptor1, descriptor2, options = { order: 2, multiplier: 25 }) {
   // general minkowski distance, euclidean distance is limited case where order is 2
   let sum = 0;
   for (let i = 0; i < descriptor1.length; i++) {
     const diff = (!options.order || options.order === 2) ? (descriptor1[i] - descriptor2[i]) : (Math.abs(descriptor1[i] - descriptor2[i]));
     sum += (!options.order || options.order === 2) ? (diff * diff) : (diff ** options.order);
   }
   return (options.multiplier || 20) * sum;
 }
 // invert distance to similarity, normalize to given range and clamp
 const normalizeDistance = (dist, order, min, max) => {
   if (dist === 0) return 1; // short circuit for identical inputs
   const root = order === 2 ? Math.sqrt(dist) : dist ** (1 / order); // take root of distance
   const norm = (1 - (root / 100) - min) / (max - min); // normalize to range
   const clamp = Math.max(Math.min(norm, 1), 0); // clamp to 0..1
   return clamp;
 };
 async function detect(input) {
   if (!fs.existsSync(input)) {
     log.error('Cannot load image:', input);
     process.exit(1);
   }
   const buffer = fs.readFileSync(input);
   const tensor = human.tf.node.decodeImage(buffer, 3);
   //log.state('Loaded image:', input, tensor['shape']);
   const result = await human.detect(tensor, myConfig);
   human.tf.dispose(tensor);
   //log.state('Detected faces:', result.face.length);
   return result;
 }
 
 
 // type Descriptor = Array<number>
 function match(descriptor, descriptors, options = { order: 2, multiplier: 25, threshold: 0, min: 0.2, max: 0.8 }) {
   if (!Array.isArray(descriptor) || !Array.isArray(descriptors) || descriptor.length < 64 || descriptors.length === 0 || descriptor.length !== descriptors[0].length) { // validate input
     return { index: -1, distance: Number.POSITIVE_INFINITY, similarity: 0 };
   }
 
 
   let lowestDistance = Number.MAX_SAFE_INTEGER;
   let index = -1;
   let distances=[]
   let similitudes=[]
   for (let i = 0; i < descriptors.length; i++) {
     distances[i] = distance(descriptor, descriptors[i], options);
     similitudes [i]=normalizeDistance( distances[i], options.order || 2, options.min || 0, options.max || 1);
 
     // if (res < lowestDistance) {
     //   lowestDistance = res;
     //   index = i;
     // }
     if (lowestDistance < (options.threshold || 0)) break;
   }
   // log.info(similitudes)
 
   //const normalizedSimilarity = normalizeDistance(lowestDistance, options.order || 2, options.min || 0, options.max || 1);
   similitudes[0]=human.similarity(descriptor,descriptors[0], { order: 2 });


   return { 
    
    'mean':stat.mean(similitudes),
    'variance': stat.variance(similitudes), 
    'min': stat.min(similitudes),
    'max':stat.max(similitudes) ,
    'similitudes':similitudes
 
   };
 }
 
 

  
 async function match2facesLRUD(imageUrlF,imageUrlF2,imageUrlL,imageUrlR,imageUrlU,imageUrlD) {
 
   
  await init();
  log.data('Similarity: detecting F ...\n ');
  const res1 = await detect(imageUrlF);
  
  log.data('Similarity: detecting F2 ...\n ');
  const res2 = await detect(imageUrlF2);
  
  log.data('Similarity: detecting L ...\n ');
  const res3=  await detect(imageUrlL);
  
  log.data('Similarity: detecting R ...\n ');
  const res4 = await detect(imageUrlR);
  
  log.data('Similarity: detecting U ...\n ');
  const res5 = await detect(imageUrlU);
  
  log.data('Similarity: detecting D ...\n ');
  const res6 = await detect(imageUrlD);

  if (!res1 || !res1.face || res1.face.length === 0 || !res2 || !res2.face || res2.face.length === 0) {
    log.error("res1:",res1,"\nres2: ",res2);
    log.error('Could not detect face descriptors');
    return;
    //process.exit(1);
  }
  log.data('Similarity: matching ...\n ');

  const similarity=match(res1.face[0].embedding,
    [
    res2.face[0].embedding,
    res3.face[0].embedding,
    res4.face[0].embedding,
    res5.face[0].embedding, 
    res6.face[0].embedding

  ]  );
  //const similarity = human.similarity(res1.face[0].embedding, res2.face[0].embedding, { order: 2 });
  log.data('Similarity: ', similarity);

  
  return similarity;
}
 
 
 
 async function matchfaceLRUD(imageUrlF,imageUrlL,imageUrlR,imageUrlU,imageUrlD) {
 
   
   await init();
   const res1 = await detect(imageUrlF);
   const res2 = await detect(imageUrlL);
   const res3 = await detect(imageUrlR);
   const res4 = await detect(imageUrlU);
   const res5 = await detect(imageUrlD);
 
   if (!res1 || !res1.face || res1.face.length === 0 || !res2 || !res2.face || res2.face.length === 0) {
     log.error("res1:",res1,"\nres2: ",res2);
     log.error('Could not detect face descriptors');
     return;
     //process.exit(1);
   }
 
   const similarity=match(res1.face[0].embedding,
     [
     res2.face[0].embedding,
     res3.face[0].embedding,
     res4.face[0].embedding,
     res5.face[0].embedding, 
   ]  );
   //const similarity = human.similarity(res1.face[0].embedding, res2.face[0].embedding, { order: 2 });
   //log.data('Similarity: ', similarity);
 
   return similarity;
 }
 
 async function similaritude(imageUrl1,imageUrl2) {
 
   
   await init();
   const res1 = await detect(imageUrl1);
   const res2 = await detect(imageUrl2);
   if (!res1 || !res1.face || res1.face.length === 0 || !res2 || !res2.face || res2.face.length === 0) {
     log.error("res1:",res1,"\nres2: ",res2);
     log.error('Could not detect face descriptors');
     return;
     //process.exit(1);
   }
   const similarity = human.similarity(res1.face[0].embedding, res2.face[0].embedding, { order: 2 });
   //log.data('Similarity: ', similarity);
 
   return similarity;
 }
 
 module.exports = { similaritude,matchfaceLRUD,match2facesLRUD };
 
 //main();
 

const express = require('express');
const multer = require('multer');
const path = require('path');
const sim = require('./similarity')
const app = express();


const storage = multer.diskStorage({
    destination: function (req, file, cb) {
        cb(null, 'uploads/');
    },

    filename: function (req, file, cb) {
        cb(null, file.fieldname + '-' + Date.now() + path.extname(file.originalname));
    },


});

var upload = multer({ storage: storage })

app.get('/', (req, res) => {
    res.sendFile(__dirname + '/index.html');
});

app.post('/facerecog', upload.any(), async (req, res) => {

    console.log(req.files);
    if (!req.files || !req.files[0] || !req.files[0].path || !req.files[1] || !req.files[1].path) {
        res.send({ codeErreur: 1 });
        return;
    }

    for (i = 0; i < req.files.length; i++)
        console.log(req.files[i].originalname);

    var distance;

    try {

        distance = await sim.similaritude(req.files[0].path, req.files[1].path);
        // distance = await sim.matchfaceLRUD(req.files[0].path, req.files[1].path);
        console.log('La distance entre les deux est : ' + JSON.stringify(distance));

    }
    catch (exception) {
        console.log(exception);
        res.send({ codeErreur: 2 });
        return;
    }

    res.send({ 'distance': distance });
    //res.redirect('/');

});



app.post('/lifeness', upload.any(), async (req, res) => {

    console.log(req.files);
    if (!req.files || !req.files[0] || !req.files[0].path || !req.files[1] || !req.files[1].path) {
        res.send({ codeErreur: 1 });
        return;
    }
  
    
    var distance;

    try {

        //distance = await sim.similaritude(req.files[0].path, req.files[1].path);
        distance = await sim.matchfaceLRUD(

            req.files[0].path,
            req.files[1].path,
            req.files[2].path,
            req.files[3].path,
            req.files[4].path

        );
        console.log('mean, variance, min et max entre les faces  : ' +  JSON.stringify(distance));

    }
    catch (exception) {
        console.log(exception);
        res.send({ codeErreur: 2 });
        return;
    }

    res.send({ 'distance': distance });
    //res.redirect('/');

});



app.post('/lifeness2', upload.any(), async (req, res) => {

    console.log(req.files);
    if (!req.files || !req.files[0] || !req.files[0].path || !req.files[1] || !req.files[1].path) {
        res.send({ codeErreur: 1 });
        return;
    }
  
    
    var distance;

    try {

        //distance = await sim.similaritude(req.files[0].path, req.files[1].path);
        distance = await sim.match2facesLRUD(

            req.files[0].path,   //   1
            req.files[1].path,   //   1
            req.files[2].path,
            req.files[3].path,
            req.files[4].path,
            req.files[5].path

        );
        console.log('mean, variance, min et max entre les faces  : ' +  JSON.stringify(distance));

    }
    catch (exception) {
        console.log(exception);
        res.send({ codeErreur: 2 });
        return;
    }

    res.send(distance );
    //res.redirect('/');

});



app.listen(3002);

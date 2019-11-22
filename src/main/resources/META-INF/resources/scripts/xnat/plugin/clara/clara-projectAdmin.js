/*
 * web: clara-projectAdmin.js
 * XNAT http://www.xnat.org
 * Copyright (c) 2005-2017, Washington University School of Medicine and Howard Hughes Medical Institute
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

/*!
 * Site-wide Admin UI functions for Clara UI
 */

console.log('clara-projectAdmin.js');

var XNAT = getObject(XNAT || {});
XNAT.plugin = getObject(XNAT.plugin || {});
XNAT.plugin.clara = getObject(XNAT.plugin.clara || {});

(function(factory){
    if (typeof define === 'function' && define.amd) {
        define(factory);
    }
    else if (typeof exports === 'object') {
        module.exports = factory();
    }
    else {
        return factory();
    }
}(function() {

    /* ================ *
     * GLOBAL FUNCTIONS *
     * ================ */

    var undefined,
        projectId = XNAT.data.context.project;
        rootUrl = XNAT.url.rootUrl,
        restUrl = XNAT.url.restUrl,
        csrfUrl = XNAT.url.csrfUrl,
        xml2json = new X2JS();

    function spacer(width) {
        return spawn('i.spacer', {
            style: {
                display: 'inline-block',
                width: width + 'px'
            }
        })
    }

    function unCamelCase(string){
        string = string.replace(/([A-Z])/g, " $1"); // insert a space before all capital letters
        return string.charAt(0).toUpperCase() + string.slice(1); // capitalize the first letter to title case the string
    }

    function errorHandler(e, title, closeAll) {
        console.log(e);
        title = (title) ? 'Error Found: ' + title : 'Error';
        closeAll = (closeAll === undefined) ? true : closeAll;
        var errormsg = (e.statusText) ? '<p><strong>Error ' + e.status + ': ' + e.statusText + '</strong></p><p>' + e.responseText + '</p>' : e;
        XNAT.dialog.open({
            width: 450,
            title: title,
            content: errormsg,
            buttons: [
                {
                    label: 'OK',
                    isDefault: true,
                    close: true,
                    action: function () {
                        if (closeAll) {
                            xmodal.closeAll();

                        }
                    }
                }
            ]
        });
    }

    /* ======================== *
     * DISPLAY INSTALLED MODELS*
     * ======================== */

    var projectModels;

    XNAT.plugin.clara.projectModels = projectModels =
        getObject(XNAT.plugin.clara.projectModels || {});

    projectModels.installedModels = [];

    var getModelsUrl = function(){
        return rootUrl("/xapi/clara/models/"+projectId);
    };
    var getModelResourcesUrl = function(id,label){
        // return rootUrl("/data/experiments/"+id+"/resources/"+label+"/files?format=json")
        return rootUrl("/data/experiments/"+id+"/resources/Model/files?format=json")
    };

    function launchOnThisModel(model){
        var presets = JSON.stringify({ "model": model.id });
        return spawn('button.btn.btn-sm.primary.launchModel', {
            onclick: function(e){
                e.preventDefault();
                XNAT.plugin.clara.claraTrain.openDialog(presets);
            }
        }, 'Launch Training');
    }
    function viewModelReportButton(model){
        var id = model.id;
        return spawn('button.btn.btn-sm.viewModel', {
            style: { 'margin-right': '6px' },
            onclick: function(e){
                e.preventDefault();
                window.location.assign(rootUrl('/data/experiments/'+id+'?format=html'));
            }
        }, 'View Model');
    }
    function publishModelButton(model){
        // does nothing for now
        return spawn('button.btn.btn-sm.disabled',{
            onclick: function(e){
                e.preventDefault();
            }
        }, [ spawn('i.fa.fa-cloud-upload', {title: 'Upload Model to Cloud'}) ]);
    }

    // create data table
    projectModels.table = function(container, callback) {

        // initialize the table - we'll add to it below
        var pmTable = XNAT.table({
            className: 'clara-project-models xnat-table',
            style: {
                width: '100%',
                marginTop: '15px',
                marginBottom: '15px'
            }
        });

        // add table header row
        pmTable.tr()
            .th({addClass: 'left', html: '<b>Model Name</b>'})
            .th('<b>Model Files</b>')
            // .th('<b>Training Runs on Model</b>')
            .th('<b>Status</b>')
            .th('<b>Actions</b>');

        // get project models
        XNAT.xhr.getJSON({
            url: getModelsUrl(),
            fail: function(e){ errorHandler(e,"Could not retrieve models for "+projectId)},
            success: function(data){
                var modelIndex = Object.keys(data);
                modelIndex.forEach(function(k){
                    projectModels.installedModels.push({ "id": k, "label":data[k], "files":[] });
                });

                if(projectModels.installedModels.length){
                    projectModels.installedModels.forEach(function(model){
                        var files = [];
                        if (model.files) {
                            files = files.concat(files,model.files);
                        }

                        pmTable.tr({ id: model.id, data: {"model" : model.label }})
                            .td(model.label)
                            .td({ addClass: "model-files" }, files.join(', '))
                            // .td("0")
                            .td("Unpublished")
                            .td([['div.center', [
                                launchOnThisModel(model),
                                spacer(6),
                                publishModelButton(model)
                            ]]])
                    });
                }
                else {
                    pmTable.tr()
                        .td({ colspan: 5, html: 'No models have been installed in this project.'});
                }
                if (container){
                    $$(container).append(pmTable.table);
                }

                if (isFunction(callback)) {
                    callback(pmTable.table);
                }
            }
        })
    };

    projectModels.showFiles = function(table){
        var $table = $(table);
        // populate files after individual REST calls complete

        // include in callback function
        showModelCounts();

        if (projectModels.installedModels.length){
            projectModels.installedModels.forEach(function(model,i){
                XNAT.xhr.getJSON({
                    url: getModelResourcesUrl(model.id,model.label),
                    fail: function(e){ errorHandler(e,"Could not retrieve resource files from model: "+model.label); },
                    success: function(data){
                        // build a simple array of model filenames
                        var filenames = [];
                        data.ResultSet.Result.forEach(function(result){
                            filenames.push(result.Name)
                        });

                        // append model files to table
                        var $cell = $table.find('tr#'+model.id).find('.model-files');
                        $cell.append(filenames.join('<br>'));

                        // store filenames in context object
                        projectModels.installedModels[i]['files'] = filenames;
                    }
                })
            })
        }


    };

    function showModelCounts(){
        showCounts("model")
    }

    projectModels.buildList = function(container, callback){
        XNAT.xhr.getJSON({
            url: getModelsUrl(),
            fail: function (e) {
                errorHandler(e, "Could not retrieve models for " + projectId)
            },
            success: function (data) {
                // empty array if it was previously populated
                projectModels.installedModels = [];

                var modelIndex = Object.keys(data);
                modelIndex.forEach(function (k) {
                    projectModels.installedModels.push({"id": k, "label": data[k], "files": [], "training": []});
                });

                if (projectModels.installedModels.length){
                    projectModels.installedModels.forEach(function(model){
                        container.append(spawn('div.modelContainer',[
                            spawn('h3.modelTitle',[
                                model.label,
                                spawn('span.pull-right',[
                                    launchOnThisModel(model)
                                ]),
                                spacer(6),
                                spawn('span.pull-right',[
                                    viewModelReportButton(model)
                                ])
                            ]),
                            spawn('div.clearfix.clear'),
                            spawn('div.modelTrainingList',{ id: model.id+'-training', html: 'No training runs yet.' })
                        ]))
                    })
                }
            }
        });

        if (isFunction(callback)) callback();
    };

    projectModels.init = projectModels.refresh = function(refresh){
        refresh = refresh || false;
        var $modelList = $('div#proj-clara-model-list-container');
        $modelList.empty();
        // projectModels.table($modelList,projectModels.showFiles);
        projectModels.buildList($modelList, projectTrainingRuns.init);

        if (!refresh){
            var $footer = $modelList.parents('.panel').find('.panel-footer');
            var newModel = spawn('button.new-model.btn.btn-sm.submit', {
                html: 'Install New Model',
                onclick: function(){
                    // XNAT.plugin.collections.collectionCreator.open();
                    XNAT.dialog.message({
                        title: 'Feature Not Supported',
                        content: 'Currently, models can only be installed by bash script. See a site admin for help.'
                    })
                }
            });

            // add the 'add new' button to the panel footer
            $footer.append(spawn('div.pull-right', [
                newModel
            ]));
            $footer.append(spawn('div.clear.clearFix'));
        }
    };

    /* ========================= *
     * DISPLAY INSTALLED CONFIGS *
     * ========================= */

    var projectTrainingConfigs;

    XNAT.plugin.clara.projectTrainingConfigs = projectTrainingConfigs =
        getObject(XNAT.plugin.clara.projectTrainingConfigs || {});

    projectTrainingConfigs.installedConfigs = [];

    var getConfigsUrl = function(){
        return rootUrl("/xapi/clara/config/project/"+projectId);
    };
    var getConfigUrl = function(id){
        return rootUrl("/xapi/clara/config/"+id+"/template");
    };
    var getConfigParamsUrl = function(id){
        return rootUrl("/xapi/clara/config/"+id+"/parameters");
    };

    // create data table
    projectTrainingConfigs.table = function(container, callback) {

        // initialize the table - we'll add to it below
        var ptcTable = XNAT.table({
            className: 'clara-project-training-configs xnat-table',
            style: {
                width: '100%',
                marginTop: '15px',
                marginBottom: '15px'
            }
        });

        // add table header row
        ptcTable.tr()
            .th({addClass: 'left', html: '<b>Training Config Name</b>'})
            .th('<b>Default Params</b>')
            .th('<b>Actions</b>');

        function editConfigButton(configId,label){
            return spawn('button.btn.btn-sm.edit-config-button',{
                html: "Edit Config",
                data: { "configid":configId },
                onclick: function(){
                    XNAT.plugin.clara.claraTrain.configEditor(configId,{"readonly":false,"label":label})
                }
            });
        }

        // get project configs
        XNAT.xhr.getJSON({
            url: getConfigsUrl(),
            fail: function(e){ errorHandler(e,"Could not retrieve models for "+projectId)},
            success: function(data){
                var configIndex = Object.keys(data);
                configIndex.forEach(function(k){
                    projectTrainingConfigs.installedConfigs.push({ "id": k, "label":data[k], "params": {} });
                });

                if(projectTrainingConfigs.installedConfigs.length){
                    projectTrainingConfigs.installedConfigs.forEach(function(config){
                        ptcTable.tr({ id: config.id, data: {"config" : config.label }})
                            .td(config.label)
                            .td({addClass: "config-params"})
                            .td([[ 'div.center', [editConfigButton(config.id,config.label)]]])
                    });
                }
                else {
                    ptcTable.tr()
                        .td({ colspan: 3, html: 'No models have been installed in this project.'});
                }
                if (container){
                    $$(container).append(ptcTable.table);
                }

                if (isFunction(callback)) {
                    callback(ptcTable.table);
                }
            }
        })
    };

    projectTrainingConfigs.showParams = function(table){
        var $table = $(table);
        // populateParams after individual REST calls complete
        if(projectTrainingConfigs.installedConfigs.length){
            projectTrainingConfigs.installedConfigs.forEach(function(config){
                XNAT.xhr.getJSON({
                    url: getConfigParamsUrl(config.id),
                    fail: function(e){ errorHandler(e,"Could not retrieve params for config "+config.label+" for project "+projectId); },
                    success: function(data){
                        // winnow out container params from model config params and store in an object to display
                        var params = [],
                            paramsObj = {},
                            keys = Object.keys(data);
                        keys.forEach(function(key){
                            params.push(data[key].display + ": "+data[key].default);
                            paramsObj[key] = data[key];
                        });

                        // append config params to table
                        var $cell = $table.find('tr#'+config.id).find('.config-params');
                        $cell.append(params.join('<br>'));

                        // store config params in context object
                        config.params = paramsObj;
                    }
                })
            });
        }

        // also show config counts
        showCounts("config")
    };

    function showCounts(item){
        var cssClass="."+item+"-count";
        $(document).find(cssClass).empty();
        switch(item){
            case "model":
                if (projectModels.installedModels.length) {
                    $(document).find(cssClass).append(" ("+projectModels.installedModels.length+")")
                }
                break;
            case "config":
                if (projectTrainingConfigs.installedConfigs.length) {
                    $(document).find(cssClass).append(" ("+projectTrainingConfigs.installedConfigs.length+")")
                }
                break;
            case "runs":
                if (projectTrainingRuns.list.length) {
                    $(document).find(cssClass).append(" ("+projectTrainingRuns.list.length+")")
                }
                break;
            default:
                console.log("Error: can't show counts for unrecognized object "+item);
                break;
        }
    }

    projectTrainingConfigs.init = function(){
        var $configList = $('div#proj-clara-training-config-list-container');
        $configList.empty();
        projectTrainingConfigs.table($configList, projectTrainingConfigs.showParams);

        var $footer = $configList.parents('.panel').find('.panel-footer');
        var newConfig = spawn('button.new-config.btn.btn-sm.submit', {
            html: 'New Training Config',
            // onclick: function(){
            //     XNAT.plugin.collections.collectionCreator.open();
            // }
        });

        // add the 'add new' button to the panel footer
        $footer.append(spawn('div.pull-right', [
            newConfig
        ]));
        $footer.append(spawn('div.clear.clearFix'));
    };

    try {
        projectTrainingConfigs.init();
        // projectTrainingConfigs.showParams();
    } catch(e) {
        errorHandler(e);
    }

    /* ================================ *
     * DISPLAY TRAINING SESSIONS / RUNS *
     * ================================ */

    var projectTrainingRuns;

    XNAT.plugin.clara.projectTrainingRuns = projectTrainingRuns =
        getObject(XNAT.plugin.clara.projectTrainingRuns || {});

    projectTrainingRuns.list = [];

    var getTrainingRunsUrl = function(){
        return rootUrl("/xapi/clara/train/project/"+projectId);
    };
    var getTrainingRunUrl = function(id){
        return rootUrl("/xapi/clara/train/project/"+projectId+"/"+id);
    };

    function viewTrainingExperimentLink(run){
        return spawn('a',{ href: rootUrl('/data/experiments/'+run.id+'?format=html') },run.label );
    }
    function viewTensorBoardButton(id){
        return spawn('button.btn.btn-sm.disabled.view-training-board-button',{
            onclick: function(){
                // do something
            }
        }, [
            spawn('i.fa.fa-bar-chart',{ title: 'View Tensor Board' })
        ])
    }
    function downloadResultsButton(id,resourceName){
        return spawn('button.btn.btn-sm.download-training-run-button',{
            data: { "runid":id },
            onclick: function(){
                window.location.assign(rootUrl('/data/experiments/'+id+'/resources/'+resourceName+'/files?format=zip'));
            }
        }, [
            spawn('i.fa.fa-download',{ title: 'Download Results' })
        ]);
    }
    function promoteModelButton(modelId,sessionId){
        return spawn('button.btn.btn-sm.promote-model-button',{
            data: { 'sessionid': sessionId, 'modelid': modelId },
            onclick: function(){
                // XNAT.plugin.clara.projectTrainingRuns.verifyTrainingFiles(id,projectTrainingRuns.promoteModel)
                XNAT.plugin.clara.projectTrainingRuns.promoteModel(modelId,sessionId)
            }
        },[
            spawn('i.fa.fa-hand-o-up',{ title: 'Promote Training Results to New Model' })
        ])
    }

    // create data table
    projectTrainingRuns.table = function(container, model, callback) {

        // initialize the table - we'll add to it below
        var ptrTable = XNAT.table({
            className: 'clara-project-training-runs xnat-table',
            style: {
                width: '100%',
                marginTop: '15px',
                marginBottom: '15px'
            }
        });

        // add table header row
        ptrTable.tr()
            .th({addClass: 'left', html: '<b>Training Run</b>'})
            .th('<b>Parameters</b>')
            .th('<b>Launch Date</b>')
            // .th('<b>Status</b>')
            .th('<b>Actions</b>');

        var modelTrainingList = model.training.sort(function(a,b){ return (a.id < b.id) ? -1 : 1 });

        if(modelTrainingList.length){
            modelTrainingList.forEach(function(run){
                ptrTable.tr({ id: run.id, data: {"training-run" : run.label }})
                    .td({ style: { 'word-break':'break-all', 'max-width':'360px'}},viewTrainingExperimentLink(run))
                    .td({ addClass: 'training-run-params'})
                    .td({ addClass: 'training-run-date' })
                    // .td({ addClass: 'training-run-status' })
                    .td([[ 'div.center.training-run-actions', [viewTensorBoardButton(run.id) ]]])
            });
        }
        else {
            ptrTable.tr()
                .td({ colspan: 5, html: 'No training runs have been launched in this project.'});
        }
        if (container){
            $$(container).empty();
            $$(container).append(ptrTable.table);
        }

        if (isFunction(callback)) {
            callback(ptrTable.table);
        }

    };

    projectTrainingRuns.viewTrainingRunXml = function(id, opts){
        // var readonly = (opts) ? opts.readonly : false;
        var readonly = true;
        XNAT.xhr.ajax({
            method: 'GET',
            contentType: 'application/xml',
            url: getTrainingRunUrl(id),
            fail: function(e){ errorHandler(e,"Could not retrieve XML for "+id)},
            success: function(data){
                var xmlData = new XMLSerializer().serializeToString(data);
                _source = spawn ('textarea', xmlData);

                _editor = XNAT.app.codeEditor.init(_source, {
                    language: 'xml'
                });

                _editor.openEditor({
                    title: 'View Training Run Experiment: ' + opts.label,
                    classes: 'plugin-xml',
                    buttons: {
                        ok: {
                            label: 'OK',
                            isDefault: true,
                            close: true
                        },
                        cancel: {
                            label: 'Cancel',
                            close: true
                        }
                    },
                    height: 680,
                    afterShow: function(dialog, obj){
                        obj.aceEditor.setReadOnly(readonly);
                    }
                });
            }
        })
    };

    projectTrainingRuns.verifyTrainingFiles = function(id,callback){
        // verifies that this training run has resource files that could be used in future training or publishing

        XNAT.xhr.get({
            url: rootUrl('/data/experiments/'+id+'/resources/Results'),
            fail: function(e){ errorHandler(e,"Could not retrieve Results resource for "+id)},
            success: function(xmlData){
                var jsonData = xml2json.xml2json(xmlData);
                try {
                    var resourceFilesFound = jsonData.Catalog.entries.entry;
                    if (resourceFilesFound.length) {
                        if (isFunction(callback)) callback(id,resourceFilesFound);
                    }
                    else {
                        errorHandler({
                            status: '400',
                            statusText: 'No Resources Found',
                            responseText: 'Cannot proceed, no results files were found in this Training Run.'
                        });
                    }
                }
                catch(e){
                    errorHandler(e,"Could not retrieve resource files, process cannot continue.");
                    console.log("verifyTrainingFiles:", e);
                }

            }
        })
    };

    projectTrainingRuns.promoteModel = function(modelId,sessionId){
        // open a modal that allows user to set parameters for model promotion / publishing
        var model = projectModels.installedModels.filter(function(model){ return model.id === modelId})[0];

        XNAT.dialog.open({
            title: 'Convert Training Results To Model',
            width: 600,
            content: spawn('form.promoteTrainingResults', [spawn('div.panel')]),
            beforeShow: function (obj) {
                var inputArea = obj.$modal.find('.promoteTrainingResults').find('.panel');
                inputArea.append(spawn('!',[
                    spawn('div.message',{style: {'margin-bottom':'1em'}},'This function allows you to take the resulting files from a Training Run and promote them to a new model. This algorithm takes the "Final" version of the checkpoint file.'),
                    XNAT.ui.input.hidden({
                        name: 'sessionId',
                        value: sessionId
                    }).spawned,
                    XNAT.ui.input.hidden({
                        name: 'project',
                        value: projectId
                    }).spawned,
                    XNAT.ui.panel.input({
                        name: 'label',
                        label: 'Model Name',
                        value: model.label,
                        data: { 'modelname': model.label }
                    })
                ]));
            },
            afterShow: function(obj){
                var inputArea = obj.$modal.find('.promoteTrainingResults').find('.panel');
            },
            buttons: [
                {
                    label: 'OK',
                    isDefault: true,
                    close: false,
                    action: function(obj){
                        // pull form values
                        var formInputs = convertFormToObject(obj.$modal.find('form').serializeArray());

                        // ensure that model names are not duplicated
                        // validate()

                        XNAT.xhr.ajax({
                            method: 'POST',
                            url: csrfUrl('/xapi/clara/train/'+formInputs.sessionId+'/createModel/'+formInputs.project+'/'+formInputs.label),
                            fail: function(e){
                                errorHandler(e,"Could Not Create New Model")
                            },
                            success: function(data){
                                xmodal.message({ content: "New model created: "+data, okAction: function(){ xmodal.closeAll()} });
                                XNAT.plugin.clara.projectModels.refresh(true);
                            }
                        })
                    }
                },
                {
                    label: 'Cancel',
                    isDefault: false,
                    close: true
                }
            ]
        })
    };

    function convertFormToObject(formInputs){
        var formData = {};
        formInputs.forEach(function(input){
            formData[input.name] = input.value
        });
        return formData;
    }

    function objToArray(obj){
        var array = [], keys = Object.keys(obj);
        keys.forEach(function(key){ array.push(key + ": "+obj[key]) });
        return array;
    }

    projectTrainingRuns.showXmlAttributes = function(table){
        // Training experiment data is returned as XML by default. This must be parsed.

        var $table = $(table);
        // Params
        if(projectTrainingRuns.list.length){
            projectTrainingRuns.list.forEach(function(run){
                XNAT.xhr.ajax({
                    method: 'GET',
                    contentType: 'application/xml',
                    url: getTrainingRunUrl(run.id),
                    fail: function(e){ errorHandler(e,"Could not retrieve training run "+run.label+" for project "+projectId); },
                    success: function(data){
                        var jsonData = xml2json.xml2json(data),
                            $tr = $table.find('tr#'+run.id);

                        // show params
                        var paramsObj = JSON.parse(jsonData.TrainSession.parameters.toString());
                        var paramsList = objToArray(paramsObj);
                        $tr.find('.training-run-params').append(paramsList.join('<br>'));
                        run.params = paramsObj;

                        // show timestamp
                        var launchDate = jsonData.TrainSession.launchTime.toString().replace('T',' ').replace('Z',' ');
                        $tr.find('.training-run-date').append(launchDate);

                        // show status
                        // var status = jsonData.TrainSession.status.toString();

                        // show download if resource files exist
                        var resources = (typeof jsonData.TrainSession.resources !== "undefined") ? jsonData.TrainSession.resources.resource : null;
                        if (isArray(resources)){
                            var results = resources.filter(function(r){ return r['_label'] === 'Results' });
                            if (results.length) {
                                $tr.find('.training-run-actions').append(spawn('!',[
                                    spacer(6),
                                    downloadResultsButton(run.id,'Results'),
                                    spacer(6),
                                    promoteModelButton(run.modelId, run.id),
                                    spacer(6),
                                    publishModelButton(run)
                                ]));
                                // manually set status
                                // status = 'complete';
                            }
                        }

                        // $tr.find('.training-run-status').append(unCamelCase(status));

                    }
                })
            });
        }

        // also show training run counts
        showCounts("runs")
    };

    projectTrainingRuns.init = projectTrainingRuns.refresh = function(){

        // get training runs for this project, then sort by model.
        XNAT.xhr.getJSON({
            url: getTrainingRunsUrl(),
            fail: function (e) {
                errorHandler(e, "Could not retrieve training runs for " + projectId)
            },
            success: function (data) {
                // reset and rebuild cached list
                projectTrainingRuns.list = [];

                var sessionIndex = Object.keys(data);
                sessionIndex.forEach(function (k) {
                    projectTrainingRuns.list.push( data[k] );
                });

                projectTrainingRuns.list.forEach(function(run){
                    projectModels.installedModels.filter(function(model){ return model.id === run.modelId})[0].training.push(run)
                });

                // iterate over every model and render a table of training runs for each
                projectModels.installedModels.forEach(function(model){
                    var $modelTrainingList = $(document).find('#'+model.id+'-training');
                    projectTrainingRuns.table($modelTrainingList,model,projectTrainingRuns.showXmlAttributes)
                });

            }
        });

    };


    try {
        projectModels.init();
    } catch(e) {
        errorHandler(e);
    }

}));
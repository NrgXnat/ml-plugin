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

console.log('clara-siteAdmin.js');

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
        csrfUrl = XNAT.url.csrfUrl;

    function spacer(width) {
        return spawn('i.spacer', {
            style: {
                display: 'inline-block',
                width: width + 'px'
            }
        })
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
        return rootUrl("/data/experiments/"+id+"/resources/"+label+"/files?format=json")
    };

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
            .th('<b>Training Runs on Model</b>')
            .th('<b>Status</b>')
            .th('<b>Actions</b>');

        function launchOnThisModel(model){
            var presets = JSON.stringify({ "model": model.id });
            return spawn('button.btn.btn-sm.primary.launchModel', {
                onclick: function(e){
                    e.preventDefault();
                    XNAT.plugin.clara.claraTrain.openDialog(presets);
                }
            }, 'Launch Training');
        }
        function publishModelButton(model){
            // does nothing for now
            return spawn('button.btn.btn-sm.disabled',{
                onclick: function(e){
                    e.preventDefault();
                }
            }, 'Publish');
        }

        // get project models
        XNAT.xhr.getJSON({
            url: getModelsUrl(),
            fail: function(e){ errorHandler(e,"Could not retrieve models for "+projectId)},
            success: function(data){
                var modelIndex = Object.keys(data);
                modelIndex.forEach(function(k){
                    projectModels.installedModels.push({ "id": k, "label":data[k], "files":[] });
                });
                console.log(data,projectModels.installedModels);

                if(projectModels.installedModels.length){
                    projectModels.installedModels.forEach(function(model){
                        var files = [];
                        if (model.files) {
                            files = files.concat(files,model.files);
                        }

                        pmTable.tr({ id: model.id, data: {"model" : model.label }})
                            .td(model.label)
                            .td({ addClass: "model-files" }, files.join(', '))
                            .td("0")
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

    projectModels.init = function(){
        var $modelList = $('div#proj-clara-model-list-container');
        $modelList.empty();
        projectModels.table($modelList,projectModels.showFiles);

        var $footer = $modelList.parents('.panel').find('.panel-footer');
        var newModel = spawn('button.new-model.btn.btn-sm.submit', {
            html: 'Install New Model',
            // onclick: function(){
            //     XNAT.plugin.collections.collectionCreator.open();
            // }
        });

        // add the 'add new' button to the panel footer
        $footer.append(spawn('div.pull-right', [
            newModel
        ]));
        $footer.append(spawn('div.clear.clearFix'));
    };

    try {
        projectModels.init();
    } catch(e) {
        errorHandler(e);
    }

    /* ========================= *
     * DISPLAY INSTALLED CONFIGS *
     * ========================= */

    var projectTrainingConfigs;

    XNAT.plugin.clara.projectTrainingConfigs = projectTrainingConfigs =
        getObject(XNAT.plugin.clara.projectTrainingConfigs || {});

    projectTrainingConfigs.installedConfigs = [];

    var getConfigsUrl = function(){
        return rootUrl("/xapi/clara/train/configs/"+projectId);
    };
    var getConfigUrl = function(label){
        return rootUrl("/xapi/clara/train/template/"+projectId+"/"+label);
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

        // get project models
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
                    url: getConfigUrl(config.label),
                    fail: function(e){ errorHandler(e,"Could not retrieve config "+config.label+" for project "+projectId); },
                    success: function(data){
                        // winnow out container params from model config params and store in an object to display
                        var params = [],
                            paramsObj = {},
                            exclude = ["train","validate","test"],
                            keys = Object.keys(data);
                        keys.forEach(function(key){
                            if (!exclude.contains(key)) {
                                params.push(key + ": "+data[key]);
                                paramsObj[key] = data[key];
                            }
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
        if (item === "model"){
            if (projectModels.installedModels.length) {
                $(document).find(cssClass).append(" ("+projectModels.installedModels.length+")")
            }
        }
        else if (item === "config"){
            if (projectTrainingConfigs.installedConfigs.length) {
                $(document).find(cssClass).append(" ("+projectTrainingConfigs.installedConfigs.length+")")
            }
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

}));
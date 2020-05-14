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

    var undef;
    var projectId = XNAT.data.context.project || getQueryStringValue('project');
    var rootUrl   = XNAT.url.rootUrl;
    var restUrl   = XNAT.url.restUrl;
    var csrfUrl   = XNAT.url.csrfUrl;
    var xml2json  = new X2JS();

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
        closeAll = (closeAll === undef) ? true : closeAll;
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
                projectModels.installedModels.sort(function(a,b){ return (a.id > b.id)? -1: 1 });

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
                    });
                    showModelCounts();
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
                onclick: function(e){

                    e.preventDefault();

                    // form with file input to render
                    var modelNameInput = spawn('input|type=text|name=model-name|size=30|placeholder=Model Name|required');

                    var fileForm$ = $.spawn('form#model-upload', {
                        style: { padding: '10px', fontSize: '13px' }
                    }, [
                        ['p', ['Training Model Name: ', modelNameInput]],
                        ['p', 'Select a Training Model to upload:'],
                        // ['input|type=hidden|name=projectId', {
                        //     // pick up value of selected PACS
                        //     value: $('#select-pacs').val()
                        // }],
                        ['br'],
                        ['input|type=file|name=modelFile|accept=.zip,.tgz,.tar.gz|required']
                    ]);

                    var fileForm = fileForm$[0];

                    XNAT.dialog.open({
                        title: 'Upload Training Model',
                        width: 320,
                        content: fileForm,
                        beforeShow: function(obj){
                            modelNameInput.classList.remove('error');
                            modelNameInput.classList.remove('invalid');
                        },
                        okLabel: 'Upload',
                        okClose: false,
                        okAction: function(obj){
                            var modelName = modelNameInput.value.replace(/([!@#$%^&*\'\"\[\]]|\-|\s)+/g,'_'); // replace all spaces and special chars
                            if (!modelName) {
                                XNAT.dialog.message('Error', 'The Model Name is required');
                                modelNameInput.classList.add('error');
                                modelNameInput.classList.add('invalid');
                                return false;
                            }
                            xmodal.loading.open('Installing Model...');

                            var postModel = XNAT.xhr.post({
                                url: rootUrl('/xapi/clara/models/model/' + projectId + '/' + modelName),
                                data: (new FormData(fileForm)),
                                cache: false,
                                contentType: false,
                                processData: false,
                                dataType: 'text', // what's the RESPONSE?
                                success: function(data){
                                    console.log(data);
                                    var results = [];
                                    xmodal.loading.close();
                                    obj.close();
                                    XNAT.ui.banner.top(3000, 'Training Model uploaded.', 'success');
                                    XNAT.plugin.clara.projectModels.init('refresh');
                                },
                                failure: function(){
                                    xmodal.loading.close();
                                    console.warn('error...');
                                    console.warn(arguments);
                                    XNAT.dialog.message('Error', 'An error occurred uploading the Training Model.');
                                }
                            });
                        }
                    });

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
        ptcTable.thead();
        ptcTable.tr()
            .th({addClass: 'left', html: '<b>Training Config Name</b>'})
            .th('<b>Config Template</b>')
            .th('<b>Config Params</b>')
            .th('<b>Dataset Template</b>')
            .th('<b>Dataset Params</b>')
            .th('<b>Actions</b>');

        // make sure there's a <tbody>
        ptcTable.tbody();

        function editConfigButton(configId){
            var configEditPage = XNAT.url.rootUrl('/app/action/XDATActionRouter/xdataction/edit/search_element/clara%3AtrainConfig/search_field/clara%3AtrainConfig.ID/search_value/'+configId+'/popup/false/project/'+projectId);

            return spawn('button.btn.btn-sm.edit-config-button',{
                html: "<i class='fa fa-pencil' title='Edit Full Config'></i>",
                data: { "configid":configId },
                onclick: function(){
                    window.location.assign(configEditPage);
                }
            });
        }
        function deleteConfigButton(configId,label){
            return spawn('button.btn.btn-sm.delete-config-button',{
                html: "<i class='fa fa-trash-o' title='Delete Config'></i>",
                data: { "configid":configId },
                onclick: function(){
                    XNAT.xhr.ajax({
                        url: csrfUrl('/xapi/clara/config/'+configId),
                        method: 'DELETE',
                        success: function(){
                            XNAT.ui.banner.top(3000,'Successfully Deleted Config '+label,'success');
                            XNAT.plugin.clara.projectTrainingConfigs.init('refresh');
                        }
                    })
                }
            })
        }
        function viewConfigTemplate(configId,label){
            return spawn('button.btn.btn-sm.view-config-template-button',{
                html: "View Config",
                data: { "configid":configId },
                onclick: function(){
                    // XNAT.plugin.clara.claraTrain.editConfigTemplate(configId, {"readonly": true, "label": label})
                    XNAT.xhr.getJSON({
                        url: rootUrl('/xapi/clara/config/project/'+projectId+'/'+configId+'/template'),
                        success: function(data){
                            XNAT.dialog.open({
                                title: 'View Training Config Template',
                                width: 650,
                                content: '<div id="config-json"></div>',
                                beforeShow: function(obj){
                                    var container = obj.$modal.find('div#config-json');
                                    container.empty().append(prettifyJSON(data));
                                },
                                buttons: [
                                    {
                                        label: 'OK',
                                        isDefault: true,
                                        close: true
                                    },
                                    {
                                        label: 'Edit Config',
                                        close: true,
                                        action: function(){
                                            XNAT.plugin.clara.claraTrain.editConfigTemplate(configId, {"readonly": false, "label": label})
                                        }
                                    }
                                ]
                            })
                        }
                    })
                }
            });
        }

        function configLink(configId,label){
            return spawn('a',{ href: rootUrl('/data/experiments/'+configId+'?format=html'), style: { 'font-weight':'bold'} },label);
        }

        function parseConfigDefaultParams(config, data){
                    // winnow out container params from
                    // model config params and store
                    // in an object to display
                    var params = [];
                    var paramsObj = {};

                    Object.keys(data).forEach(function (key) {
                        paramsObj[key] = data[key];
                        paramsObj[key].default = JSON.parse(data[key].default);
                        params.push('' +
                            // '<b>' +
                            data[key].display +
                            // '</b>' +
                            // ' (' + key + ')' +
                            '');
                    });

            // store config params in context object
            config.params = paramsObj;
            config.paramKeys = params;

            return {
                params: config.params,
                paramKeys: config.paramKeys
            };

        }

        function getConfigDefaultParams(config, success, failure){
            return XNAT.xhr.getJSON(getConfigParamsUrl(config.id)).done(function(data){
                if (success && isFunction(success)) {
                    success.apply(this, arguments);
                }
            }).fail(function(e){
                if (failure && isFunction(failure)) {
                    failure.apply(this, arguments);
                }
                errorHandler(e, 'Could not retrieve params for config ' + config.label + ' for project ' + projectId);
            });
        }

        function configDefaultsDialog(id, defaults){

            var paramOptions = [
                {
                    name: 'epochs',
                    display: 'Epochs',
                    description: ''
                },
                {
                    name: 'learning_rate',
                    display: "Learning Rate",
                    description: ''
                },
                {
                    name: 'multi_gpu',
                    display: "Multi-GPU",
                    description: ''
                },
                {
                    name: 'num_training_epoch_per_valid',
                    display: "Validation Frequency in Epochs",
                    description: ''
                },
                {
                    name: 'train_summary_recording_interval',
                    display: "!training.attributes.train_summary_recording_interval!",
                    description: ''
                },
                {
                    name: 'use_scanning_window',
                    display: "!training.attributes.use_scanning_window!",
                    description: ''
                },
                // {
                //     name: 'train',
                //     display: "!training.attributes.train!",
                //     description: ''
                // },
                // {
                //     name: 'validate',
                //     display: "!training.attributes.validate!",
                //     description: ''
                // },
                null
            ];


            // define the columns here to make sure we have matching <th> and <td> cells
            function tableColumns(param){
                param = param || {};
                return [
                    {
                        th: ['th.left.text-left', { style: { background: 'none' }}, [
                                ['b', 'Param Name']
                        ]],
                        td: ['td', [
                                ['b', { title: param.name }, param.display]
                        ]]
                    },
                    {
                        th: ['th', { style: { background: 'none' }}, [
                                ['b', 'Default']
                        ]],
                        td: ['td', [
                                ['div.center', { title: param.name }, defaults[param.name] ? defaults[param.name]['default'] : '&ndash;']
                        ]]
                    },
                    {
                        th: ['th', { style: { background: 'none' } }, [
                                ['b', 'Configurable?']
                        ]],
                        td: ['td.center', [
                            XNAT.ui.input.switchbox({
                                value: param.name,
                                name: param.name,
                                title: param.display,
                                checked: defaults.hasOwnProperty(param.name),
                                // onText: param.onText || 'Configurable',
                                // offText: param.offText || 'Not Configurable',
                                _____: null
                            }).get()
                        ]]
                    }
                ];
            }

            XNAT.dialog.open({
                title: 'Set Configurable Parameters',
                width: 650,
                content: XNAT.ui.panel.init({
                    header: false,
                    border: false,
                    padding: 0,
                    body: spawn('div', [
                        ['div.info', [
                            'Use the interface below to view parameter default values and set which parameters can be modified when launching a training session.'
                        ]],
                        ['br'],
                        ['style', '\n' +
                            'table.extra-pad th, table.extra-pad td { padding: 8px 16px; }\n' +
                        ''],
                        ['table.xnat-table.rows-only.extra-pad', {
                            style: { width: '100%', border: 'none', borderCollapse: 'collapse' }
                        }, [
                            ['thead', { style: { border: '1px solid #aaa', background: '#f0f0f0' } }, [
                                ['tr', tableColumns().map(function(col, i){
                                    return spawn.apply(null, col.th)
                                })]
                            ]],
                            ['tbody', { style: { border: '1px solid #ccc' } }, paramOptions.map(function(param, i){
                                return !param ? '' : ['tr', tableColumns(param).map(function(col, i){
                                    return spawn.apply(null, col.td)
                                })]
                            })]
                        ]]
                    ]),
                    footer: '' ||
                        false //||
                    // [
                    //     ['div.pull-right.float-right.text-right', [
                    //         ['button|type=button.btn.btn1', {
                    //             onclick: function (e) {
                    //                 e.preventDefault();
                    //
                    //             }
                    //         }, 'Save Config Defaults']
                    //     ]],
                    //     ['div.clear.clearfix']
                    // ]
                }).get(),
                buttons: [
                    {
                        label: 'Save',
                        isDefault: true,
                        close: false,
                        action: function(dlg){
                            var setDefaults = dlg.dialog$.find('input:checked').toArray().map(function(input){
                                return input.name
                            });
                            console.log(setDefaults);
                            XNAT.xhr.putJSON({
                                url: rootUrl('/xapi/clara/config/project/' + projectId + '/' + id + '/parameters'),
                                data: JSON.stringify(setDefaults)
                            }).done(function(){
                                dlg.close(100);
                            });
                            // XNAT.dialog.message('Saving...', 'Going to save now...', 'Save', function(msg){
                            //     console.log('do the save');
                            //     obj.dialog$.fadeOut(2000, function(){
                            //         obj.destroy()
                            //     });
                            // })
                        }
                    },
                    {
                        label: 'Cancel',
                        close: true
                    }
                ]
            })
        }

        function editConfigDefaultParams(config) {
            getConfigDefaultParams(config).done(function(data){

                var obj = parseConfigDefaultParams(config, data);
                var noDefaults = isEmptyObject(obj.params);


                configDefaultsDialog(config.id, obj.params)

            })
        }

        function viewDatasetTemplate(id){
            return spawn('button.btn.btn-sm',{
                onclick: function(e){
                    e.preventDefault();
                    XNAT.xhr.getJSON({
                        url: rootUrl('/xapi/clara/config/project/'+projectId+'/'+id+'/dataset/template'),
                        success: function(data){
                            XNAT.dialog.open({
                                title: 'View Training Dataset JSON',
                                width: 550,
                                content: '<div id="dataset-json"></div>',
                                beforeShow: function(obj){
                                    var container = obj.$modal.find('div#dataset-json');
                                    container.empty().append(prettifyJSON(data));
                                },
                                buttons: [
                                    {
                                        label: 'OK',
                                        isDefault: true,
                                        close: true
                                    }
                                ]
                            })
                        }
                    })
                }
            },'View Template');
        }
        function viewDatasetParams(id){
            return spawn('button.btn.btn-sm',{
                onclick: function(e){
                    e.preventDefault();
                    XNAT.xhr.getJSON({
                        url: rootUrl('/xapi/clara/config/project/'+projectId+'/'+id+'/dataset/parameters'),
                        success: function(data){
                            XNAT.dialog.open({
                                title: 'View Dataset Parameters',
                                width: 550,
                                content: '<div id="param-json"></div>',
                                beforeShow: function(obj){
                                    var container = obj.$modal.find('div#param-json');
                                    container.append(prettifyJSON(data));
                                },
                                buttons: [
                                    {
                                        label: 'OK',
                                        isDefault: true,
                                        close: true
                                    }
                                ]
                            })
                        }
                    })
                }
            },'View Params');
        }

        // get project configs
        XNAT.xhr.getJSON({
            url: getConfigsUrl(),
            success: function(data){

                var configIndex = Object.keys(data).sort();

                projectTrainingConfigs.installedConfigs = configIndex.map(function(k, i){
                    return { "id": k, "label":data[k], "params": {} };
                });

                if(projectTrainingConfigs.installedConfigs.length){
                    projectTrainingConfigs.installedConfigs.forEach(function(config){

                        var cfgParams = spawn('div.config-params.center', [
                            ['button.enable-params.btn.btn-sm', {
                                title: config.id + ': Defaults',
                                html: 'View / Enable',
                                // data: {
                                //     params: obj.paramKeys.join(',')
                                // },
                                onclick: function(e){
                                    e.preventDefault();
                                    editConfigDefaultParams(config)
                                }
                            }]
                        ]);

                        ptcTable
                            .tr({
                                // id: config.id,
                                addClass: 'highlight',
                                data: {
                                    'id': config.id,
                                    'config': config.label
                                }
                            })
                            .td([configLink(config.id, config.label)])
                            .td([['div.center', [viewConfigTemplate(config.id, config.label)]]])
                            .td([['div.center', [cfgParams]]])
                            .td([['div.center', [viewDatasetTemplate(config.id)]]])
                            .td([['div.center', [viewDatasetParams(config.id)]]])
                            .td([['div.center', [editConfigButton(config.id, config.label), spacer(6), deleteConfigButton(config.id, config.label)]]]);

                        // get the config params and render them to the cell
                        // renderConfigTrainingParams(config, $(cfgParamsContainer))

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
            },
            failure: function(e){ errorHandler(e,"Could not retrieve models for "+projectId)}
        })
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

        var $configList = $('div#proj-clara-training-config-list-container').empty();

        projectTrainingConfigs.table($configList);

        var $footer = $configList.closest('.panel').find('.panel-footer').empty();

        // add the 'add new' button to the panel footer
        $footer.append(spawn('!', [
            ['div.pull-right', [
                ['button.new-config.btn.btn-sm.submit', {
                    html: 'New Training Config',
                    onclick: function(){
                        // XNAT.plugin.clara.claraTrain.createConfig();
                        window.location.assign(XNAT.url.rootUrl('/app/template/XDATScreen_edit_clara_trainConfig.vm/project/'+projectId));
                    }
                }]
            ]],
            ['div.clear.clearfix']
        ]));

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
    var liveTrainingViewUrl = function(id){
        return window.location.origin + rootUrl('/training/'+id+'-live'+'/')
    };
    var archivedTrainingViewUrl = function(id){
        return window.location.origin + rootUrl('/training/'+id+'/')
    };

    function viewTrainingExperimentLink(run){
        return spawn('a',{ href: rootUrl('/data/experiments/'+run.id+'?format=html') },run.label );
    }
    function viewLiveTensorBoardButton(sessionId){
        return spawn('button.btn.btn-sm.view-training-board-button',{
            style: { color: '#393' },
            onclick: function(){
                xmodal.loading.open({title: "Launching Live TensorBoard Container"});

                window.setTimeout(function(){

                    // check for a live running container.
                    XNAT.xhr.ajax({
                        url: liveTrainingViewUrl(sessionId),
                        method: 'GET',
                        fail: function(e){
                            xmodal.loading.close();
                            XNAT.dialog.message({
                                title: "TensorBoard Launch Error",
                                content: "Could not open a Live TensorBoard View for this training run. Perhaps it has already completed?"
                            });
                            console.log("TensorBoard Launch Error",e);
                        },
                        success: function(){
                            xmodal.loading.close();
                            XNAT.ui.dialog.iframe(
                                liveTrainingViewUrl(sessionId),
                                'View Live TensorBoard for Training Run',
                                800,
                                '85%',
                                {
                                    footer: {
                                        content: "If content does not load successfully, try refreshing the window."
                                    },
                                    buttons: {
                                        close: {
                                            label: 'Close',
                                            isDefault: true,
                                            close: true
                                        },
                                        refresh: {
                                            label: 'Refresh',
                                            isDefault: false,
                                            action: function(obj){
                                                obj.$modal.find('iframe').prop('src',liveTrainingViewUrl(sessionId));
                                            }
                                        }
                                    }
                                }
                            )
                        }
                    })
                }, 2000);
            }
        }, [
            spawn('i.fa.fa-bar-chart',{ title: 'View Live Tensor Board on Training In Progress' })
        ])
    }

    function viewTensorBoardButton(sessionId){
        return spawn('button.btn.btn-sm.view-training-board-button',{
            onclick: function(){
                projectTrainingRuns.viewTensorBoard(sessionId)
            }
        }, [
            spawn('i.fa.fa-bar-chart',{ title: 'View Archived Tensor Board' })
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
    projectTrainingRuns.viewTensorBoard = function(sessionId){
        // check for the existence of the tensorboard command
        var tbCommands = XNAT.plugin.clara.claraTrain.commands
                             .filter(function(command){ return command['wrapper-name'] === "tensorboard-session" });

        if (!tbCommands.length) {
            XNAT.dialog.message('This project needs the "tensorboard-session" command enabled.');
            return false;
        }
        else {
            var command = tbCommands[0];
            xmodal.loading.open({title: "Launching TensorBoard Container"});

            XNAT.xhr.ajax({
                url: csrfUrl('/xapi/wrappers/'+command['wrapper-id']+'/root/xnat:trainSession/launch?session='+sessionId),
                method: 'POST',
                fail: function(e){
                    xmodal.loading.close();
                    XNAT.dialog.message({
                        title: "TensorBoard Launch Error",
                        content: "Could not open TensorBoard for this training run. Do you already have a TensorBoard container running? If so, please stop that container and try this command again."
                    });
                    console.log("TensorBoard Launch Error",e);
                },
                success: function(data){
                    window.setTimeout(function(){
                        xmodal.loading.close();
                        var containerId = data['container-id'];
                        XNAT.ui.dialog.iframe(
                            archivedTrainingViewUrl(sessionId),
                            'View TensorBoard for Training Run',
                            800,
                            '85%',
                            {
                                onClose: function () {
                                    // kill the container that runs the TensorBoard view
                                    XNAT.xhr.ajax({
                                        url: csrfUrl('/xapi/projects/'+projectId+'/containers/' + containerId + '/kill'),
                                        method: 'POST',
                                        fail: function (e) {
                                            errorHandler(e, "Could not kill TensorBoard container")
                                        },
                                        success: function () {
                                            XNAT.ui.dialog.closeAll();
                                            console.log('TensorBoard container killed', containerId);
                                        }
                                    })
                                },
                                footer: {
                                    content: "If content does not load successfully, try refreshing the window."
                                },
                                buttons: {
                                    close: {
                                        label: 'Close',
                                        isDefault: true,
                                        close: true
                                    },
                                    refresh: {
                                        label: 'Refresh',
                                        isDefault: false,
                                        action: function(obj){
                                            obj.$modal.find('iframe').prop('src',archivedTrainingViewUrl(sessionId));
                                        }
                                    }
                                }
                            }
                        )
                    }, 2000);
                }
            })
        }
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
                        .td([[ 'div.center.training-run-actions', [viewLiveTensorBoardButton(run.id), spacer(6), viewTensorBoardButton(run.id) ]]])
            });
        }
        else {
            ptrTable.tr()
                    .td({ colspan: 5, html: 'No training runs have been launched on this model.'});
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
                        size: 50,
                        data: { 'modelname': model.label }
                    }),
                    XNAT.ui.panel.element({
                        label: "Select Model",
                        html: spawn('select',{name: 'useBestModel', addClass: 'best-model-selector'}, [
                            spawn('option',{value: 'false', selected: true }, 'Use Final Model'),
                            spawn('option',{value: 'true'}, 'Use Best Model')
                        ])
                    }).spawned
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
                        if  (XNAT.plugin.clara.projectModels.installedModels.filter(function(model){ return model.label === formInputs.label }).length) {
                            obj.$modal.find('input[name=label]').addClass('invalid');
                            XNAT.dialog.message({
                                title: 'Error',
                                content: 'Please specify a unique model name'
                            });
                            return false;
                        }

                        xmodal.loading.open({
                            title: 'Preparing to convert training results'
                        });

                        XNAT.xhr.ajax({
                            method: 'POST',
                            url: csrfUrl('/xapi/clara/train/'+formInputs.sessionId+'/createModel/'+formInputs.project+'/'+formInputs.label)+'&useBestModel='+formInputs.useBestModel,
                            fail: function(e){
                                xmodal.loading.close();
                                errorHandler(e,"Could Not Create New Model")
                            },
                            success: function(data){
                                xmodal.loading.close();
                                XNAT.ui.dialog.closeAll();
                                XNAT.ui.dialog.message({
                                    title: "Process Complete",
                                    content: "New model created: "+data,
                                    buttons: [
                                        {
                                            label: 'OK',
                                            isDefault: true,
                                            close: true
                                        }
                                    ]
                                });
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
                    // don't store training runs that are orphaned from deleted models
                    if (typeof data[k].modelId !== "undefined") projectTrainingRuns.list.push( data[k] );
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
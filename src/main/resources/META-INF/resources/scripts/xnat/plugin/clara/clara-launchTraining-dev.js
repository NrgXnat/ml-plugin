/*
 * web: clara-launchTraining.js
 * XNAT http://www.xnat.org
 * Copyright (c) 2005-2017, Washington University School of Medicine and Howard Hughes Medical Institute
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

/*!
 * Site-wide Admin UI functions for Clara UI
 */

console.log('clara-launchTraining-dev.js');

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
                            XNAT.dialog.closeAll();
                        }
                    }
                }
            ]
        });
    }

    /* =================== *
     * TRAINING RUN CONFIG *
     * =================== */

    var claraTrain;

    XNAT.plugin.clara.claraTrain = claraTrain =
        getObject(XNAT.plugin.clara.claraTrain || {});

    function getConfig(id){
        return XNAT.plugin.clara.projectTrainingConfigs.installedConfigs.filter(function(config){ return config.id === id });
    }

    claraTrain.commands = [];

    claraTrain.openDialog = function(presets){
        
        presets = firstObject(presets, JSON.parse(presets));
        
        // check for valid prerequisites for launch
        var models = XNAT.plugin.clara.projectModels.installedModels || [];
        var configs = XNAT.plugin.clara.projectTrainingConfigs.installedConfigs || [];
        var collections = XNAT.plugin.collection.projCollections.savedCollections || [];

        if (!models.length || !configs.length || !collections.length) {
            errorHandler({
                status: 'Clara Component Check',
                statusText: 'Incomplete',
                responseText: "Could not launch training. Please ensure that you have at least one installed model, config, and data collection."
            }, "Could not launch training", true);
            return false;
        }

        function modelSelector(models){

            var NAME = 'model';
            var PRESET = presets[NAME] ? presets[NAME] : null;
            var oneItem = models.length === 1;

            var options = [
                ['option', { disabled: 'disabled', selected: !oneItem }, 'Select Model']
            ];

            models.forEach(function(model, i){
                var VALUE = model.id;
                options.push(['option', {
                    value: VALUE,
                    selected: (oneItem && i === 0) || (PRESET === VALUE)
                }, model.label])
            });

            return XNAT.ui.panel.element({
                label: 'Select Model',
                body: spawn('select.required', { name: NAME }, options)
            }).get()
            
        }

        function collectionSelector(collections){

            var NAME = 'collection';
            var PRESET = presets[NAME] ? presets[NAME] : null;
            var oneItem = collections.length === 1;
            
            var options = [
                ['option', { disabled: 'disabled', selected: !oneItem }, 'Select Collection']
            ];
            
            collections.forEach(function(collection, i){
                var VALUE = collection.id;
                options.push(['option', {
                    value: VALUE,
                    selected: (oneItem && i === 0) || (PRESET === VALUE)
                }, collection.name])
            });

            return XNAT.ui.panel.element({
                label: 'Select Data Collection',
                body: spawn('select.required', { name: NAME }, options)
            }).get()

        }

        function configSelector(configs){

            var NAME = 'config';
            var PRESET = presets[NAME] ? presets[NAME] : null;
            var oneItem = configs.length === 1;

            var options = [
                ['option', { disabled: 'disabled', selected: !oneItem }, 'Select Config']
            ];

            configs.forEach(function(config, i){
                var VALUE = config.id;
                options.push(['option', {
                    value: VALUE,
                    selected: (oneItem && i === 0) || (PRESET === VALUE)
                }, config.label])
            });

            return XNAT.ui.panel.element({
                label: 'Select Training Configuration',
                body: spawn('select.required.train-config-selector', {
                    name: NAME
                }, options)
            }).get()

        }

        function commandSelector(commands){

            var selector;
            var NAME = 'processingId';
            var PRESET = presets[NAME] ? presets[NAME] : null;
            var oneItem = commands.length === 1;

            var options = [
                ['option', { disabled: 'disabled', selected: !oneItem }, 'Select Command']
            ];

            commands.forEach(function(command, i){
                var VALUE = command['wrapper-id'];
                if (command.enabled) {
                    options.push(['option', { 
                        value: VALUE, 
                        selected: (oneItem && i === 0) || (PRESET === VALUE)
                    }, command['command-name']]);
                }
            });

            if (options.length) {
                selector = spawn('select.train-command-selector', { name: NAME }, options);
            }
            else {
                selector = spawn('div.error', 'No commands available.');
            }

            return XNAT.ui.panel.element({
                label: 'Select Processing Command',
                name: 'processingId',
                body: selector
            }).get();
        }

        XNAT.dialog.open({
            title: 'Launch Training Run',
            width: 600,
            content: spawn('form.trainingRunParams', [
                ['div.panel', [
                    modelSelector(models),
                    collectionSelector(collections),
                    configSelector(configs),
                    ['hr'],
                    commandSelector(claraTrain.commands),
                    ['hr'],
                    ['div.configurableParams']
                ]]
            ]),
            // beforeShowx: function (obj) {
            //     var inputArea = obj.$modal.find('.trainingRunParams').find('.panel');
            //     inputArea.append(spawn('!', [
            //         XNAT.ui.panel.element({
            //             label: "Select Model",
            //             body: spawn('select', { name: "model", addClass: "required" }, modelOptions(models))
            //         }).spawned,
            //         XNAT.ui.panel.element({
            //             label: "Select Data Collection",
            //             body: spawn('select', {
            //                 name: "collection",
            //                 addClass: "required"
            //             }, collectionSelector(collections))
            //         }).spawned,
            //         XNAT.ui.panel.element({
            //             label: "Select Training Configuration",
            //             body: spawn('select', {
            //                 name: "config",
            //                 addClass: "required train-config-selector"
            //             }, configSelector(configs))
            //         }).spawned
            //     ]));
            //     inputArea.append(spawn('hr'));
            //     inputArea.append(commandSelector());
            //     inputArea.append(spawn('hr'));
            //     inputArea.append(spawn('div.configurableParams'));
            // },
            // beforeShow: function(obj){
            //     var inputArea = obj.$modal.find('.trainingRunParams').find('.panel');
            //     if (presets){
            //         if (!isObject(presets)) presets = JSON.parse(presets);
            //         Object.keys(presets).forEach(function(key){
            //             inputArea.find('select[name='+key+']').find('option[value='+presets[key]+']').prop('selected','selected');
            //         })
            //     }
            // },
            buttons: [
                {
                    label: 'Launch Training',
                    isDefault: true,
                    close: false,
                    action: function(obj){
                        var modelMenu$ = obj.$modal.find('select[name=model]');
                        var collectionMenu$ = obj.$modal.find('select[name=collection]');
                        var configMenu$ = obj.$modal.find('select[name=config]');
                        var procIdMenu$ = obj.$modal.find('select[name=processingId]');

                        var LABEL = [
                            modelMenu$.find('option:selected').html(),
                            configMenu$.find('option:selected').html(),
                            Date.now()
                        ].join('_');

                        var trainingObj = {
                            parameters: {
                                modelId: modelMenu$.val(),
                                collectionId: collectionMenu$.val(),
                                configurationId: configMenu$.val(),
                                processingId: procIdMenu$.val(),
                                label: LABEL
                            }
                        };

                        obj.$modal.find('.params').each(function(){
                            var key = this.name;
                            trainingObj.parameters[key] = this.value;
                        });

                        xmodal.loading.open({
                            title: 'Preparing to launch training'
                        });

                        XNAT.xhr.postJSON({
                            // method: 'POST',
                            // contentType: 'application/json',
                            // processData: false,
                            url: csrfUrl('/xapi/clara/train/launch'),
                            data: JSON.stringify( trainingObj ),
                            fail: function(e){
                                xmodal.loading.close();
                                if (e.status === 200) {
                                    XNAT.dialog.closeAll();
                                    XNAT.dialog.message({
                                        title: "Training Launched",
                                        content: "New training experiment "+e.responseText+" created."
                                    });
                                    console.log(e);
                                    XNAT.plugin.clara.projectModels.refresh(true);
                                }
                                else {
                                    errorHandler(e, "Could not launch training");
                                    console.log("launchModel: ",trainingObj)
                                }
                            },
                            success: function(data){
                                xmodal.loading.close();
                                XNAT.dialog.closeAll();
                                XNAT.dialog.message({
                                    title: "Training Launched",
                                    content: "New training experiment "+data+" created.",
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
                    label: 'Edit Config',
                    close: false,
                    action: function(obj){
                        var selectedConfig = obj.$modal.find('select[name=config]').find('option:selected');
                        XNAT.plugin.clara.claraTrain.configEditor(selectedConfig.val(),{ "readonly":false, "label":selectedConfig.html() });
                    }
                }
            ]
        })
    };


    claraTrain.saveConfig = function(obj){

        // params:

        var configId = obj.id;
        var configLabel = obj.label;
        var editorDialog = obj.dialog;  // dialog instance
        var codeEditor = obj.editor;  // editor instance

        var editorContent = codeEditor.getValue().code;
        var annotations   = (codeEditor.aceEditor.getSession().getAnnotations());
        var errors        = [];

        if (annotations.length) {
            errors = annotations.filter(function(item, i){
                return item.type && item.type === 'error'
            });
            if (errors.length) {
                errors = errors.map(function(item, i){
                    return ['li', [
                        ['b', 'line ' + (item.row + 1) + ', column ' + (item.column + 1) + ':'],
                        '<br>',
                        item.text
                    ]]
                });
                XNAT.dialog.message('Error', spawn('div.error', { style: { fontSize: '1em' } }, [
                    (errors.length === 1 ? ' An error was found:' : 'Errors were found:'),
                    ['ul', errors]
                ]));

                // DON'T SAVE if there are code errors
                return false;
            }
        }

        var newConfigLabel = configLabel ? configLabel.replace(/[1-9]*$/, function(match){
                return '' + (Number(match) + 1)
            }) : '';

        var configLabelInput = spawn('input.config-label|name=label|type=text|size=25', {
            value: newConfigLabel,
            placeholder: configLabel ? '' : 'Config Label'
        });

        function submitConfigUrl(){
            return rootUrl('/xapi/clara/config/project/' + projectId + '/' + configLabelInput.value)
        }

        XNAT.dialog.confirm({
            width: 500,
            // height: 400,
            title: 'Save New Config?',
            content: spawn('p', [
                'Save new config with name: ',
                configLabelInput
            ]),
            buttons: [
                {
                    label: 'Save',
                    close: false,
                    isDefault: true,
                    action: function(saveDlg){

                        // TODO: check for naming conflicts with existing config labels before saving


                        // DON'T SAVE if there's no label specified
                        if (!configLabelInput.value) {
                            XNAT.dialog.message('Error', 'Please enter a label name.');
                            return false;
                        }

                        console.log(codeEditor.getValue().code);

                        XNAT.xhr.postJSON({
                            url: submitConfigUrl(),
                            data: codeEditor.aceEditor.getSession().getValue(),
                            dataType: 'text' // the RESPONSE is the new experiment id for the config
                        }).done(function(response, statusText, jqXHR){

                            console.log('done?');
                            console.log(arguments);

                            if (200 <= jqXHR.status < 300) {

                                XNAT.plugin.clara.projectTrainingConfigs.init();
                                XNAT.ui.banner.top(2000, 'Training config saved.', 'success');
                                saveDlg.close();
                                editorDialog.close();

                            }
                            else {
                                errorHandler(jqXHR);
                            }


                        }).fail(function(response, statusText, jqXHR){

                            // errorHandler(jqXHR);
                            console.warn(arguments);
                            errorHandler(jqXHR);

                        }).always(function(response, statusText, jqXHR){

                            console.log(arguments);

                        })
                    }
                }
            ]
        })

    };


    claraTrain.configEditor = function(cfgId, config, opts){

        var readonly = (opts && opts.readonly) ? opts.readonly : false;
        var cfgLabel = opts.label;

        var _source = spawn('textarea', JSON.stringify(config || {}, null, 4));
        var _editor = XNAT.app.codeEditor.init(_source, {
            language: 'json'
        });

        _editor.openEditor({
            title: cfgId ? 'Edit Training Configuration <b>' + opts.label + '</b>' : 'New Training Configuration',
            height: 680,
            classes: 'plugin-json',
            footerContent: 'Save the above JSON as a new training configuration?',
            buttons: {
                save: {
                    label: 'Save as New Config',
                    isDefault: true,
                    close: false,
                    action: function(dlgObj){

                        claraTrain.saveConfig({
                            id: cfgId,
                            label: cfgLabel,
                            dialog: dlgObj,
                            editor: _editor
                        })

                    }
                },
                close: {
                    label: 'Close',
                    close: true
                }
            },
            afterShow: function(dialog, obj){
                obj.aceEditor.setReadOnly(readonly);
            }
        });

    };


    claraTrain.editConfig = function(cfgId, opts){
        return XNAT.xhr.getJSON({
            url: XNAT.url.rootUrl('/xapi/clara/config/' + cfgId + '/template'),
            success: function(data){
                claraTrain.configEditor(cfgId, data, opts)
            },
            failure: function(e){
                errorHandler(e, "Could not retrieve configuration for " + cfgId)
            }
        })
    };

    // create a NEW config from scratch
    claraTrain.createConfig = function(opts){
        return claraTrain.configEditor('', {}, opts || {});
    };


    claraTrain.renderConfigParams = function(event,select){

        var $inputArea = $(select).closest('form.trainingRunParams').find('.configurableParams').empty();

        var configId = $(select).find('option:selected').val();
        var config = getConfig(configId)[0];
        var params = Object.keys(config.params);

        if (params.length){
            params.forEach(function(param){
                var label = config.params[param].display,
                    value = config.params[param].default;
                $inputArea.append(spawn('!',[
                    XNAT.ui.panel.input({
                        name: param,
                        label: label,
                        addClass: 'params',
                        value: value || ''
                    })
                ]));
            });
        }
        else {
            $inputArea.append(spawn('p','No settable parameters for this config.'))
        }

    };

    claraTrain.setConfigParams = function(event,select){
        var configId = $(select).val();
        var config = getConfig(configId)[0];
        XNAT.form.setValues(select.form, config.params);
    };

    // event listeners

    $(document).on('click','.launch-training',function(){
        var presets = $(this).data("presets");
        claraTrain.openDialog(presets);
    });

    $(document).on('change','.train-config-selector',function(e){
        console.log(e,this);
        claraTrain.renderConfigParams(e,this);
        // claraTrain.setConfigParams(e,this);
    });

    // init -- find containers that can be run in training
    // requires container service
    claraTrain.init = function(){
        XNAT.xhr.getJSON({
            url: rootUrl('/xapi/commands/available?project='+projectId+'&xsiType=clara:trainSession'),
            fail: function(e){ errorHandler(e,"Could not retrieve clara:trainSession commands for project "+projectId) },
            success: function(data){
                if (data.length) {
                    claraTrain.commands = [].concat(data);
                }
            }
        })
    };

    $(document).ready(function(){
        XNAT.plugin.clara.claraTrain.init();
    })

}));
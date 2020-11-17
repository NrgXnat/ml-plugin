/*
 * web: clara-siteAdmin.js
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
    };

    /* =================== *
     * DISPLAY CLARA PREFS *
     * =================== */

    var prefs;

    XNAT.plugin.clara.prefs = prefs =
        getObject(XNAT.plugin.clara.prefs || {});

    function unCamelCase(string){
        string = string.replace(/([A-Z])/g, " $1"); // insert a space before all capital letters
        return string.charAt(0).toUpperCase() + string.slice(1); // capitalize the first letter to title case the string
    }

    function prefsUrl(pref){
        var url =  (pref) ? "/xapi/clara/prefs/"+pref : "/xapi/clara/prefs/";
        return XNAT.url.rootUrl(url);
    }

    prefs.panelInit = function(){
        var prefsPanel = $(document).find('div#site-clara-prefs-container');
        prefsPanel.css("margin-top","2em");
        XNAT.xhr.getJSON({
            url: prefsUrl(),
            fail: function(e){ errorHandler(e,"Could not retrieve Machine Learning preferences")},
            success: function(data){
                // returns an object of key/value pairs
                var keys = Object.keys(data);
                keys.forEach(function(k){
                    prefsPanel.append(spawn('!'),[
                        XNAT.ui.panel.input({
                            name: k,
                            label: unCamelCase(k),
                            value: data[k]
                        })
                    ])
                });
            }
        })
    };

    prefs.panelInit();

}));
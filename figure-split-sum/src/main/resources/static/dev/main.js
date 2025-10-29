(function (window, undefined) {
    var loginurl = "/public/saas/sam/admin/outframe/login/html/login.html";
    if ($("script[src='/public/saas/sam/admin/main/js/main.js']").length > 0 && $("script[src='/public/saas/sam/admin/main/js/main.js']").text() != "") {
        loginurl = $("script[src='/public/saas/sam/admin/main/js/main.js']").text();
    }

//	    如果登录是用的https,则后续都用https-----
//	    百度地图，攻击者可能会试图从https://api0.map.bdimg.com/images/openhand.cur 窃取您的信息（例如：密码、通讯内容或信用卡信息），
//	    chrome出错用不了，修改隐私设置和安全性，改为不保护，这样就可以使用百度地图了
    if (document.URL.substring(0, document.URL.indexOf(":")) == "https") {
        $('<meta http-equiv="Content-Security-Policy" content="upgrade-insecure-requests">'
            + '<meta name="Referrer" content="no-referrer-when-downgrade">'
        ).appendTo($("head"));
    }

    var startJs = {},
        //doc = document,
        mainModel = {},
        support = {'linkLoad': false},
        firstInit = true;
    mainModel.isfeishu = "";
    mainModel.isfeishulogintype = "";
    var alphaReplaceFunc = function (str) {
        if (str == null) {
            return null;
        }
        return str.replace(/\s*/g, '');
    }
    //{"src":null,"target":null,"data":null,"repalceElem":'body'}
    /*
     * 参数 ：源地址、目标地址、数据 ，组成的对象
     */
    mainModel.skipPage = function (obj) {
        if (!obj || $.type(obj) != 'object') {
            return;
        }
        /*
         * 重置上个页面缓存--------------------------------
         */
        $(document).data('swModelLoaded', false);//记录页面是否是第一次加载，第一次为false，加载完后是true
        $(document).remove('scroll');
        //$('.sw-model').data('curSwModelLoaded',false);


        mainModel.requestParam = obj;//向服务端发送的数据
        var targeturl = "" + obj.target + "?" + swModel.cacheRurrentDate;
        $.ajax({
            url: targeturl,
            dataType: "text",
            type: "get",
            success: function (data) {
                if (!obj.replaceElem || obj.replaceElem == 'body') {
                    /*
                     * 每次跳转页面都要将$(document).data("swModelLoaded",false);
                     * 使页面加载完后，可视区swModel模块加载完成。
                     */
                    $(document).data("swModelLoaded", false);
                }
                mainModel.loadArmHtml(data, obj.repalceElem);
            }
        });
    }
    /**
     * 加载新的  ------ html
     */
    mainModel.loadArmHtml = function (data, repalceElem) {
        if (!data) {
            console.log("data is null");
            return;
        }
        replaceElem = repalceElem || 'body';
        /*
         * 加载的html变量
         */
        var jQueryHtml = $(data),
            sbody = /<body>([\s\S]*)<\/body>/,
            subTitle = jQueryHtml.filter('title'),
            subScript = jQueryHtml.filter('script'),
            subLink = jQueryHtml.filter('link'),
            subBody = sbody.exec(data)[1];

//			给新加入的css添加时间（是一开始刷新或者进入第一个页面（main.js）的时间：只要不刷新或者重新进入时间是不会变的，css也不会重新下载）
        var sysCurrentDate = new Date();
        for (i = 0; subLink && i < subLink.length; i++) {
            $(subLink[i]).attr("href", $(subLink[i]).attr("href") + "?" + swModel.cacheRurrentDate);
        }
        /*
         * 当前页面html变量
         */
        var curPageScript = document.scripts,
            curPageLink = $('link');
        /*
         * 去掉script link标签中的重复
         */
//			console.log("之前已经有的");
//			$(curPageScript).each(function(i,obj){
//				//页面已有的js/css
//				console.log($(obj).attr("src"));
//			});
//			console.log("之前已经有的");
        //console.log(curPageScript);
        var subScriptObj = getSubObj(subScript, curPageScript, 'src');
        var subLinkObj = getSubObj(subLink, curPageLink, 'href');
        /*
         * 去原标题,添加新标题
         */
        $('head title').length > 0 && $('head title').remove();
        $('head').prepend(subTitle);
        /*
         * 向页面添加link标签
         */
        var flag = false;
        var link = $(subLinkObj['noExit']);
        var linkLength = link.length;
        if (linkLength) {
            if (support['linkLoad']) {
                link.on('load', function () {
                    if (--linkLength <= 0) {
                        loadJsAfterLinkLoaded(subBody, subScriptObj);
                    }
                });
            } else {
//					setTimeout(function(){
//						loadJsAfterLinkLoaded(subBody,subScriptObj);
//					},20*linkLength);
                var timeouts = setTimeout(function () {
                    loadJsAfterLinkLoaded(subBody, subScriptObj);
                    clearInterval(timeouts);
                }, 20 * linkLength);
            }
        } else {
            loadJsAfterLinkLoaded(subBody, subScriptObj);
        }
        link.appendTo($('head'));

        /*
         * 填加新页面的标题，body内容
         */
        function loadJsAfterLinkLoaded(bodyHtml, subJs) {
            $(replaceElem).children().remove();
            $(replaceElem).html(bodyHtml);
            /*
             * 动态删除当前模块js,再重新添加  为了不重新加载js,又能重新给dom绑定事件
             */
            var noJs = subJs['noExit'], unloadedJsNum = noJs.length;
//				console.log("---------------新加入的---------------------");
            noJs.appendTo($('head'));
//				console.log("---------------新加入的---------------------");
            /*
             * 下载已有的js，如果是swModel模块，调用其初始化方法
             */
//				mainModel.urladdpara("C","");
            var jsList = subJs['exit'];
            var jsListLength = jsList.length;
            var isrunmodelinit = true;
            for (i = 0; jsList && i < jsList.length; i++) {
                isrunmodelinit = false;
                $.getScript($(jsList[i]).attr('src'), function (data) {
                    jsListLength--;
                    if (jsListLength <= 0) {
                        !!swModel && swModel && swModel.allInit();
                    }
                });//从内存拿出执行（不重新下载）
            }

            if (isrunmodelinit) {
                !!swModel && swModel && swModel.allInit();
            }
        }
    }
    mainModel.init = function () {

        var ischecknewwindow = false
        if (!sessionStorage.ischecknewwindow) {
            ischecknewwindow = true;
        }
        sessionStorage.setItem('ischecknewwindow', '检查浏览器是否新开窗口和标签页');

        if (firstInit) {
            firstInit = false;
            var link2 = $('<link rel="stylesheet" type="text/css" href=' + $('link').first().attr('href') + '>');
            link2.on('load', function () {
                support['linkLoad'] = true;
                link2.remove();
            });
            link2.appendTo($('head'));
        }

        $.each(document.scripts, function (i, obj) {
            startJs[$(obj).attr('src')] = 1;
        });

        mainModel.refresh();

        $.ajax({
            url: "/saas/sam/mainModel/getUrlData?t=" + Math.round(Math.random() * 1000),
            dataType: "json",
            type: "get",
            success: function (data) {
                if (data.isfeishu && data.isfeishu == 't') {
                    mainModel.isfeishu = data.isfeishu;
                }
                if (data.isfeishulogintype && data.isfeishulogintype != null && data.isfeishulogintype != "") {
                    mainModel.isfeishulogintype = data.isfeishulogintype;
                }
                if ((!data || !data.refreshData || ischecknewwindow) && mainModel.isfeishu != 't') {
                    mainModel.skipPage({'target': loginurl});
                } else {
                    mainModel.requestParam = JSON.parse(data.refreshData);
                    if (mainModel.logintypedata && mainModel.logintypedata.loginuri != null && mainModel.requestParam && mainModel.logintypedata.loginuri != mainModel.requestParam.loginuri) {
                        mainModel.skipPage({'target': loginurl});
                    } else {
                        swModel.currentFrame = mainModel.requestParam.swModelCurrentFrame;
                        if (mainModel.requestParam.swModeluserAttr) {
                            swModel.userAttr = mainModel.requestParam.swModeluserAttr;
                        }
                        if (mainModel.requestParam.swModelsetModelNomalPara) {
                            swModel.setModelNomalPara = mainModel.requestParam.swModelsetModelNomalPara;
                        }
                        if (data.userStatus) {
                            $.extend(swModel.userAttr, JSON.parse(data.userStatus));
                        }
                        mainModel.skipPage(mainModel.requestParam);
                    }
                }
            },
            error: function (data) {
                mainModel.ajaxerror(data, "");
            }
        });
    }
    mainModel.refresh = function () {
        try {
            window.addEventListener('beforeunload', sucCallBackFunc);
        } catch (e) {
            window.onbeforeunload = sucCallBackFunc;
        }

        function sucCallBackFunc(event) {
            if (mainModel.requestParam) {
                $.extend(mainModel.requestParam, {swModelCurrentFrame: swModel.currentFrame});
                $.extend(mainModel.requestParam, {swModeluserAttr: swModel.userAttr});
                $.extend(mainModel.requestParam, {swModelsetModelNomalPara: swModel.setModelNomalPara});
                if (mainModel.logintypedata && mainModel.logintypedata.loginuri != null && mainModel.logintypedata.loginuri != "") {
                    $.extend(mainModel.requestParam, {loginuri: mainModel.logintypedata.loginuri});
                }
                var asyncval = true;
                if (navigator.userAgent.indexOf("Firefox") > -1) {
                    asyncval = false;
                }

                $.ajax({
                    url: "/saas/sam/mainModel/setUrlData",
                    data: "refreshData=" + JSON.stringify(mainModel.requestParam),
                    dataType: "text",
                    async: asyncval,
                    type: "post",
                    success: function (data) {
                    },
                    error: function (data) {
                        mainModel.ajaxerror(data, "");
                    }
                });
            } else {
                var asyncval = true;
                if (navigator.userAgent.indexOf("Firefox") > -1) {
                    asyncval = false;
                }
                $.ajax({
                    url: "/saas/sam/mainModel/setUrlData",
                    dataType: "text",
                    async: asyncval,
                    type: "post",
                    success: function (data) {
                    },
                    error: function (data) {
                        mainModel.ajaxerror(data, "");
                    }
                });
            }
        }
    }
    window.console = window.console || (function () {
        var c = {};
        c.log = c.warn = c.debug = c.info = c.error = c.time = c.dir = c.profile = c.clear = c.exception = c.trace = c.assert = function () {
        };
        return c;
    })();

    /*
     * 去掉重复数组script ,link（srcObj：新页面的js、css，deleteObj：当前页面的js、css，flag：src或href）
     */
    function getSubObj(srcObj, deleteObj, flag) {
        var obj = {}, i = 0, j = 0, label, dLabel, temp, dtemp;
        obj['exit'] = obj['noExit'] = [];
        for (i = 0; i < srcObj.length; i++) {
            for (j = 0; j < deleteObj.length; j++) {
                temp = $(srcObj[i]);
                dtemp = $(deleteObj[j]);
                lablel = flag ? temp.attr(flag) : (temp.attr('href') || temp.attr('src'));
                lablel = alphaReplaceFunc(lablel);
                dLabel = flag ? dtemp.attr(flag) : (dtemp.attr('href') || dtemp.attr('src'));
                dLabel = alphaReplaceFunc(dLabel);
                if (lablel == dLabel) {
                    !startJs[lablel] && obj['exit'].push(srcObj[i]);//将存在的放入exit
                    srcObj.splice(i, 1);//删除已经存在
                    i--;
                }
            }
        }
        obj['noExit'] = srcObj;
        return obj;
    }

    $(function () {
        var logintype = mainModel.getUrlPapa("logintype");
        if (!logintype || logintype == null || logintype == "") {
            if ($("script[src='/public/saas/unit/js/create_sw_model.js']").length > 0 && $("script[src='/public/saas/unit/js/create_sw_model.js']").text() != "") {
                logintype = $("script[src='/public/saas/unit/js/create_sw_model.js']").text();
            }
        }
        mainModel.logintype = logintype;
//			logintype = "";//由于nginx设置不好处理，暂时不用新方式
        if (logintype != null && logintype != "") {
            $.ajax({
                url: "/saas/sam/mainModel/getindexandcommoncss",
                type: "post",
                data: {"logintype": logintype},
                success: function (data) {
                    if (data != null && data != "") {
                        mainModel.logintypedata = data;
                        loginurl = mainModel.logintypedata.loginuri;
                        if (mainModel.logintypedata.commoncssuri && mainModel.logintypedata.commoncssuri != null && mainModel.logintypedata.commoncssuri != "") {
                            $('<link class="main" rel="stylesheet" href="' + mainModel.logintypedata.commoncssuri + '" type="text/css">').appendTo($('head'));
                        }
                        if (mainModel.logintypedata.commonjsuri && mainModel.logintypedata.commonjsuri != null && mainModel.logintypedata.commonjsuri != "") {
                            $('<script class="main" src="' + mainModel.logintypedata.commonjsuri + '"></script>').appendTo($('head'));
                        }
//							添加地图引用
                        var mapload = new swMap.Map();
                        mapload.LoadMapScript();
                    }
                    mainModel.init();
                    swModel.wholescreeniswhole = !swModel.wholescreeniswhole;
                    swModel.wholescreenfunc();
                },
                error: function (data) {
                    console.log(data);
                }
            });
        } else {
            mainModel.init();
        }
    });

    //IE 兼容处理
//		
//		mainModel.placeholder = function(nodes,pcolor) {
//			if($(nodes).length && !("placeholder" in document.createElement("input"))){
//				$(nodes).filter(function(i,obj){
//					var $elem = $(this);
//					if(($elem.attr('type') == 'text'||$elem.attr('type') == 'password' )&&$elem.attr('placeholder')){
//						
//						//$elem.data('preType',$elem.attr('type'));
//						//obj.setAttribute('type','text');
//						//this.type = 'text';
//						//$elem.val($elem.attr('placeholder'));
//						var placeholder = $(this).attr('placeholder') || '';
//						var span = $('<span>'+placeholder+'</span>');
//			    		var inTop = $(this).offset().top;
//			    		var selfLeft = $(this).offset().left;
//			    		var parent = $(this).parent();
//			    		while(parent.offset().left == selfLeft){
//			    			parent = parent.parent();
//			    		}
//			    		selfLeft = selfLeft - parent.offset().left;
//			    		var height = $(this).height();
//			    		span.css({'left':56+'px','height':height+'px' ,
//			    			'line-height':'60px','position': 'absolute',
//			    			'index-z':'100','border': '0px solid red',
//			    			'font-family': '"宋体","微软雅黑","Arail,Tabhoma"',
//			    	    'font-size': '16px','display':'inline-block','float':'left'});
//			    		$(this).after(span);
//						return true;
//					}
//						
//				}).on('focus',function(){
//					
//					/*if($(this).val() == placeholder){
//	                	$(this).val('') ;
//	                	this.type = $(this).data('preType');
//	                	//$(this).attr('type',$(this).data('preType'));
//	                	$(this).css('color',pcolor);
//	                } */
//				}).on('blur',function(){
//					var placeholder = $(this).attr('placeholder') || '';
//					/*if($(this).val() == ''){
//						//$(this).attr('type',$(this).data('text'));
//						this.type = 'text';
//	            		$(this).val(placeholder) ;
//	            		$(this).css('color',pcolor);
//		            } */
//				})
//			}
//		}  


    //将form中的值转换为键值对。
    mainModel.getFormJson = function (frm) {
        var o = {};
        var a;
        if (frm instanceof jQuery) {
            a = frm.find("input");
        } else {
            a = $(frm).find("input");
        }
        if (a.length >= 0) {
            findchild(o, a);
        }
        if (frm instanceof jQuery) {
            a = frm.find("select");
        } else {
            a = $(frm).find("select");
        }
        if (a.length >= 0) {
            findchild(o, a);
        }
        return o;
    }

    function findchild(o, a) {
        $.each(a, function () {
            var objname = this.name;
            if (this.type == "checkbox") {
                if (($(this).attr("oldchecked") == 't' && this.checked) || ($(this).attr("oldchecked") == 'f' && !this.checked)) {
                    objname = "";
                }
            } else if (this.type == "file") {
                objname = "";
            } else if ($(this).attr("oldchecked") && $(this).attr("oldchecked") == $(this).val()) {
                objname = "";
            }
            if (objname != "") {
                if (o[this.name] !== undefined) {
                    if (!o[this.name].push) {
                        o[this.name] = [o[this.name]];
                    }
                    if (this.type == "checkbox") {
                        if (this.checked) {
                            this.value = "t";
                        } else {
                            this.value = "f";
                        }
                    }
                    var val = this.value;
                    if ($(this).attr("lunarsolarflag") && $(this).attr("lunarsolarflag") !== undefined) {//处理阴阳历日期
                        if ($(this).attr("lunarsolarflag") == 't') {
                            val = $(this).attr("lunar");
                            o[$(this).attr("lunarsolarflagname")].push("lunarcalendar");//传给后台阴阳历标识的变量名称放在对象的属性上
                        } else {
                            val = $(this).attr("solar");
                            o[$(this).attr("lunarsolarflagname")].push("solarcalendar");//传给后台阴阳历标识的变量名称放在对象的属性上
                        }
                    }
                    o[this.name].push(val || '');
                } else {
                    if (this.type == "checkbox") {
                        if (this.checked) {
                            this.value = "t";
                        } else {
                            this.value = "f";
                        }
                    }
                    var val = this.value;
                    if ($(this).attr("lunarsolarflag") && $(this).attr("lunarsolarflag") !== undefined) {//处理阴阳历日期
                        if ($(this).attr("lunarsolarflag") == 't') {
                            val = $(this).attr("lunar");
                            o[$(this).attr("lunarsolarflagname")] = "lunarcalendar";//传给后台阴阳历标识的变量名称放在对象的属性上
                        } else {
                            val = $(this).attr("solar");
                            o[$(this).attr("lunarsolarflagname")] = "solarcalendar";//传给后台阴阳历标识的变量名称放在对象的属性上
                        }
                    }
                    o[this.name] = val || '';
                    if ($(this).attr("selecttext")) {
                        o[$(this).attr("selecttext")] = $(this).find("option:selected").text() || '';
                    }
                }
            }
        });
        return o;
    }

//		从string中，取出部分数据组成json
    mainModel.getStringJson = function (str, col, isempty, isarr) {
        if (!str || str == "" || str == null) {
            str = "{}";
        }
        var a = JSON.parse(str);
        if (a == null) {
            a = {};
        }
        var colarr = col.split(",");
        var o = {};
        if (isempty == "Y") {
            o[""] = "";
        }
        $.each(a, function (ind, obj) {
            o[obj[colarr[0]]] = obj[colarr[1]];
        });
        if (isarr == "Y") {
            var arr = [];
            arr.push(o);
            return arr;
        } else {
            return o;
        }
    }
    //获得开始进入页面时传递的参数
    mainModel.getUrlPapa = function (paraname) {
        var regx = new RegExp("(^|&)" + paraname + "=([^&]*)(&|$)", "i");
        var r = window.location.search.substr(1).match(regx);
        if (r != null) {
            return unescape(r[2]);
        }
        ;
        return null;
    }
    //alert 提示框
    mainModel.alertMessage = {};
    mainModel.alertMessage_mob = function (messagecontent, objfunc, isCancel, title, imagurl, hiddentime) {
//			限制底层滑动
        saascommons.setfixscrolltopoverflow("Y");

        mainModel.alertMessage.status = "Y";
        $('.mainModel-alert-window').remove();
        $('.mainModel-alert-warp').remove();

        var popup = '<div class="mainModel-alert-warp"></div>'
            + '<div class="mainModel-alert-window">';

        if (imagurl && imagurl != "" && imagurl != null) {
            popup += '		<div class="mainModel-alert-head clearfix">'
                + '			<img src="' + imagurl + '" class="mainModel-alert-promptImage"/>'
                + '		</div>'
        }
        if (title && title != "" && title != null) {
            popup += '<div class="mainModel-alert-title">' + title + '</div>'
        }

        popup += '		<div class="mainModel-alert-content">'
            + '			<div class="mainModel-alert-middle">'
            + '				<div class="mainModel-alert-contentText">'
            + messagecontent
            + '				</div>'
            + '			</div>'
            + '		</div>';

        if ((objfunc && objfunc != "" && objfunc != null) || (isCancel && isCancel != "" && isCancel != null)) {
            popup += '<div class="mainModel-alert-submit clearfix">';

            if ((objfunc && objfunc != "" && objfunc != null) && (isCancel && isCancel != "" && isCancel != null)) {
                popup += '<span class="mainModel-alert-sure" tabindex="0">确定</span>'
                    + '<span class="mainModel-alert-cancel" tabindex="1">取消</span>';
            } else if (objfunc && objfunc != "" && objfunc != null) {
                popup += '<span class="mainModel-alert-sure mainModel-alert-allSure" tabindex="0">确定</span>';
            } else if (isCancel && isCancel != "" && isCancel != null) {
                popup += '<span class="mainModel-alert-cancel" tabindex="1">取消</span>';
            }

            popup += '	</div>';
        }

        popup += '	</div>';

        popup = $(popup);
        popup.appendTo($('body'));

        if ($(".mainModel-alert-sure").length > 0) {
            $(".mainModel-alert-sure").click(function () {
//					解除限制底层滑动
                saascommons.setfixscrolltopoverflow("N");
                popup.remove();
                if (objfunc && objfunc != null && objfunc != "" && typeof (objfunc) == "function") {
                    objfunc();
                    objfunc = "";
                }
            });
        }
        if ($(".mainModel-alert-cancel").length > 0) {
            $(".mainModel-alert-cancel").click(function () {
//					解除限制底层滑动
                saascommons.setfixscrolltopoverflow("N");
                popup.remove();
                if (isCancel && isCancel != null && isCancel != "" && typeof (isCancel) == "function") {
                    isCancel();
                }
            });
        }

        if (hiddentime && hiddentime != "" && hiddentime != null) {
            var mainModel_alert_timer = setTimeout(function () {
                clearTimeout(mainModel_alert_timer);
                $(".mainModel-alert-window").animate({opacity: "0"}, 1000, function () {
                    popup.remove();
//						解除限制底层滑动
                    saascommons.setfixscrolltopoverflow("N");
                });
            }, hiddentime);
        }

        $(".mainModel-alert-warp").css({
            width: "100%",
            height: "100%",
            color: "#ccc",
            opacity: "0.5",
            position: "absolute",
            top: "0",
            left: "0",
            zIndex: "99",
            backgroundColor: "#ccc"
        })
        $(".mainModel-alert-window").css({
            position: "fixed",
            top: "30%",
            left: "15%",
            width: "70%",
            height: "auto",
            fontFamily: "微软雅黑",
            backgroundColor: "#fff",
            borderRadius: "0.15rem",
            zIndex: "100",
            paddingTop: "0.25rem",
            border: "1px solid #f5f5f5",
            boxShadow: "1px 1px 1px 1px rgba(0,0,0,0.1)"
        });
        $(".mainModel-alert-title").css({
            width: "100%",
            height: "0.35rem",
            textAlign: "center",
            lineHeight: "0.35rem",
            fontSize: "0.3rem",
            color: "#333"
        })
        $(".mainModel-alert-head").css({width: "100%", height: "auto", textAlign: "center", margin: "0 0 0.2rem 0"});
        $(".mainModel-alert-promptImage").css({width: "0.7rem", height: "0.7rem", margin: "0 auto"});
        $(".mainModel-alert-content").css({
            width: "100%",
            minHeight: "1rem",
            fontSize: "0.26rem",
            margin: "0.2rem auto",
            display: "table",
            textAlign: "center",
            overflow: "hidden"
        });
        $(".mainModel-alert-middle").css({display: "table-cell", verticalAlign: "middle"});
        $(".mainModel-alert-contentText").css({
            width: "80%",
            margin: "0 auto",
            lineHeight: "0.3rem",
            color: "#666",
            fontSize: "0.26rem"
        });
        $(".mainModel-alert-submit").css({width: "100%", height: "0.8rem", borderTop: "1px solid #ccc"});
        $(".mainModel-alert-sure").css({
            width: "50%",
            height: "100%",
            display: "inline-block",
            lineHeight: "0.8rem",
            textAlign: "center",
            fontSize: "0.28rem",
            color: "#fa3c3c",
            fontWeight: "bold",
            float: "left",
            cursor: "pointer",
            outline: "none",
            webkitTapHighlightColor: "rgba(0,0,0,0)"
        });
        $(".mainModel-alert-allSure").css({
            width: "100%",
            height: "100%",
            display: "inline-block",
            lineHeight: "0.8rem",
            textAlign: "center",
            fontSize: "0.28rem",
            color: "#fa3c3c",
            fontWeight: "bold",
            outline: "none",
            webkitTapHighlightColor: "rgba(0,0,0,0)"
        })
        $(".mainModel-alert-cancel").css({
            width: "49%",
            height: "100%",
            display: "inline-block",
            lineHeight: "0.8rem",
            textAlign: "center",
            fontSize: "0.28rem",
            fontWeight: "bold",
            float: "left",
            cursor: "pointer",
            borderLeft: "1px solid #ccc",
            outline: "none",
            webkitTapHighlightColor: "rgba(0,0,0,0)"
        });

        $('.mainModel-alert-sure').focus();
    }
    mainModel.alertMessage_platform = function (messagecontent, objfunc, isCancel, title, imagurl, hiddentime) {
        $('.mainModel-alert-window').remove();
        $('.mainModel-alert-warp').remove();
        var popup = '<div class="mainModel-alert-warp"></div>'
            + '<div class="mainModel-alert-window">';
        if (imagurl && imagurl != "" && imagurl != null) {
            popup += '<div class="mainModel-alert-head clearfix">'
                + '<img src="' + imagurl + '" class="mainModel-alert-promptImage"/>'
                + '</div>'
        }
        if (title && title != "" && title != null) {
            popup += '<div class="mainModel-alert-title">' + title + '</div>'
        }
        popup += '<div class="mainModel-alert-content">'
            + '<div class="mainModel-alert-middle">'
            + '<div class="mainModel-alert-contentText">'
            + messagecontent
            + '</div>'
            + '</div>'
            + '</div>';
        if ((objfunc && objfunc != "" && objfunc != null) || (isCancel && isCancel != "" && isCancel != null)) {
            popup += '<div class="mainModel-alert-submit clearfix">';
            if ((objfunc && objfunc != "" && objfunc != null) && (isCancel && isCancel != "" && isCancel != null)) {
                popup += '<span class="mainModel-alert-sure" tabindex="0">确定</span>'
                    + '<span class="mainModel-alert-cancel" tabindex="1">取消</span>';
            } else if (objfunc && objfunc != "" && objfunc != null) {
                popup += '<span class="mainModel-alert-sure mainModel-alert-allSure" tabindex="0">确定</span>';
            } else if (isCancel && isCancel != "" && isCancel != null) {
                popup += '<span class="mainModel-alert-cancel" tabindex="1">取消</span>';
            }
            popup += '</div>';
        }
        popup += '</div>';
        popup = $(popup);
        popup.appendTo($('body'));

        if ($(".mainModel-alert-sure").length > 0) {
            $(".mainModel-alert-sure").click(function () {
                popup.remove();
                if (objfunc && objfunc != null && objfunc != "" && typeof (objfunc) == "function") {
                    objfunc();
                    objfunc = "";
                }
                $(document).off("keydown", mainModelDocumentKeypress);
            });
        }
        if ($(".mainModel-alert-cancel").length > 0) {
            $(".mainModel-alert-cancel").click(function () {
                popup.remove();
                if (isCancel && isCancel != null && isCancel != "" && typeof (isCancel) == "function") {
                    isCancel();
                }
                $(document).off("keydown", mainModelDocumentKeypress);
            });
        }

        if (hiddentime && hiddentime != "" && hiddentime != null) {
            var mainModel_alert_timer = setTimeout(function () {
                clearTimeout(mainModel_alert_timer);
                $(".mainModel-alert-window").animate({opacity: "0"}, 1000, function () {
                    popup.remove();
                    $(document).off("keydown", mainModelDocumentKeypress);
                });
            }, hiddentime);
        }

        //键盘关闭
        function mainModelDocumentKeypress(e) {
            e = e || window.event;
            p = e.target;
            if (e.keyCode == 13) {
                stopEvent(e);
                mainModel.alertMessage.status = "N";
                popup.remove();
                if ($(p).html() == "确定") {
                    if (objfunc && objfunc != null && objfunc != "" && typeof (objfunc) == "function") {
                        objfunc();
                    }
                }
                $(document).off("keydown", mainModelDocumentKeypress);
            }
        }

        $(document).on("keydown", mainModelDocumentKeypress);

        $(".mainModel-alert-warp").css({
            width: "100%",
            height: "100%",
            color: "#ccc",
            opacity: "0.5",
            position: "absolute",
            top: "0",
            left: "0",
            zIndex: "99",
            backgroundColor: "#ccc"
        })
        $(".mainModel-alert-window").css({
            position: "fixed",
            top: "30%",
            left: "50%",
            marginLeft: "-180px",
            width: "360px",
            height: "auto",
            fontFamily: "微软雅黑",
            backgroundColor: "#fff",
            borderRadius: "5px",
            zIndex: "100",
            border: "1px solid #f5f5f5",
            boxShadow: "1px 1px 1px 1px rgba(0,0,0,0.1)"
        });
        $(".mainModel-alert-title").css({
            width: "100%",
            height: "26px",
            textAlign: "center",
            lineHeight: "26px",
            fontSize: "14px",
            color: "#333"
        })
        $(".mainModel-alert-head").css({width: "100%", height: "auto", textAlign: "center", margin: "0 0 5px 0"});
        $(".mainModel-alert-promptImage").css({width: "36px", height: "36px", margin: "0 auto"});
        $(".mainModel-alert-content").css({
            width: "100%",
            minHeight: "40px",
            fontSize: "12px",
            margin: "10px auto",
            display: "table",
            textAlign: "center",
            overflow: "hidden"
        });
        $(".mainModel-alert-middle").css({display: "table-cell", verticalAlign: "middle"});
        $(".mainModel-alert-contentText").css({
            width: "80%",
            margin: "0 auto",
            lineHeight: "22px",
            color: "#666",
            fontSize: "12px"
        });
        $(".mainModel-alert-submit").css({width: "100%", height: "30px", borderTop: "1px solid #ccc"});
        $(".mainModel-alert-sure").css({
            width: "50%",
            height: "100%",
            display: "inline-block",
            lineHeight: "30px",
            textAlign: "center",
            fontSize: "0.28rem",
            color: "#fa3c3c",
            fontWeight: "bold",
            float: "left",
            cursor: "pointer",
            outline: "none",
            webkitTapHighlightColor: "rgba(0,0,0,0)"
        });
        $(".mainModel-alert-allSure").css({
            width: "100%",
            height: "100%",
            display: "inline-block",
            lineHeight: "30px",
            textAlign: "center",
            fontSize: "0.28rem",
            color: "#fa3c3c",
            fontWeight: "bold",
            outline: "none",
            webkitTapHighlightColor: "rgba(0,0,0,0)"
        })
        $(".mainModel-alert-cancel").css({
            width: "49%",
            height: "100%",
            display: "inline-block",
            lineHeight: "30px",
            textAlign: "center",
            fontSize: "0.28rem",
            fontWeight: "bold",
            float: "left",
            cursor: "pointer",
            borderLeft: "1px solid #ccc",
            outline: "none",
            webkitTapHighlightColor: "rgba(0,0,0,0)"
        });
        $('.mainModel-alert-sure').focus();
    }
//		提示内容，确定按钮和回调方法，取消按钮和回调方法，标题，图片，提示框渐隐时间（毫秒）
    mainModel.alertMessage = function (messagecontent, objfunc, isCancel, surebuttoncontent, cancelbuttoncontent, otherbuttoncontent, otherfunc) {
        mainModel.alertMessage.status = "Y";
        var surebut = "确定";
        var canclebut = "取消";
        if (surebuttoncontent && surebuttoncontent != null && surebuttoncontent != "") {
            surebut = surebuttoncontent;
        }
        if (cancelbuttoncontent && cancelbuttoncontent != null && cancelbuttoncontent != "") {
            canclebut = cancelbuttoncontent;
        }
        $('.mainModel-alert-window').remove();
        var popup = $('<div class="mainModel-alert-window">'
            + '    <div class="mainModel-alert-shadow"><input type="hidden" name="mainModelAlertSubmit" value="" /></div>'
            + '    <div class="mainModel-alert-outframe">'
            + '		<div class="mainModel-alert-head clearfix">'
            + '			<span class="mainModel-alert-head-prompt">提示信息！</span>'
            + '			<span class="mainModel-alert-head-delete">X</span>'
            + '		</div>'
            + '		<div class="mainModel-alert-content">'
            + '			<div class="mainModel-alert-middle">'
            + '				<div class="mainModel-alert-contentText">'
            + messagecontent
            + '				</div>'
            + '			</div>'
            + '		</div>'
            + '		<div class="mainModel-alert-submit clearfix">'
            + '			<span class="mainModel-alert-other" tabindex="2">' + otherbuttoncontent + '</span>'
            + '			<span class="mainModel-alert-cancel" tabindex="1">' + canclebut + '</span>'
            + '			<span class="mainModel-alert-sure" tabindex="0">' + surebut + '</span>'
            + '		</div>'
            + '    </div>'
            + '</div>');

        popup.appendTo($('body'));

        $(".mainModel-alert-head-delete").click(function () {
            popup.remove();
            $(document).off("keydown", mainModelDocumentKeypress);
            if (isCancel && isCancel != null && isCancel != "") {
                if (typeof (isCancel) == "function") {
                    isCancel();
                }
            } else if (objfunc && objfunc != null && objfunc != "" && typeof (objfunc) == "function") {
                objfunc();
                objfunc = "";
            }
        });
        $(".mainModel-alert-sure").click(function () {
            popup.remove();
            if (objfunc && objfunc != null && objfunc != "" && typeof (objfunc) == "function") {
                objfunc();
                objfunc = "";
            }
            $(document).off("keydown", mainModelDocumentKeypress);
        });

        $(".mainModel-alert-cancel").click(function () {
            popup.remove();
            $(document).off("keydown", mainModelDocumentKeypress);
            if (isCancel && isCancel != null && isCancel != "" && typeof (isCancel) == "function") {
                isCancel();
            }
        });

        $(".mainModel-alert-other").click(function () {
            popup.remove();
            $(document).off("keydown", mainModelDocumentKeypress);
            if (otherfunc && otherfunc != null && otherfunc != "" && typeof (otherfunc) == "function") {
                otherfunc();
            }
        });

        var shadowWidth = $(window).width();
        var shadowHeight = $(window).height();
        $('.mainModel-alert-window').css({position: "absolute", top: "0px", left: "0px", zIndex: "11"});
        $('.mainModel-alert-shadow').css({
            width: shadowWidth,
            height: shadowHeight,
            background: "#ccc",
            opacity: "0.3"
        });
        $(".mainModel-alert-outframe").css({
            position: "absolute",
            top: "40%",
            left: "50%",
            width: "400px",
            height: "auto",
            backgroundColor: "#fff",
            border: "1px solid #ccc",
            marginLeft: "-200px",
            zIndex: "31"
        });
        $(".mainModel-alert-head").css({
            width: "100%",
            height: "25px",
            background: " -webkit-radial-gradient(left top,	#FCFCFC,#D9D9D9,#EDEDED)",
            cursor: "move"
        });
        $(".mainModel-alert-head-prompt").css({
            float: "left",
            display: "inline-block",
            fontFamily: "微软雅黑",
            fontSize: "14px",
            lineHeight: "25px",
            width: "200px",
            textIndent: "20px",
            letterSpacing: "2px"
        });
        $(".mainModel-alert-head-delete").css({
            float: "right",
            display: "inline-block",
            fontFamily: "微软雅黑",
            fontSize: "12px",
            lineHeight: "25px",
            width: "20px",
            textAlign: "center",
            cursor: "pointer",
            marginRight: "15px",
            fontWeight: "bold"
        });
        $(".mainModel-alert-content").css({
            width: "100%",
            minHeight: "auto",
            fontFamily: "微软雅黑",
            fontSize: "14px",
            marginTop: "12px",
            display: "table",
            textAlign: "center",
            overflow: "hidden"
        });
        $(".mainModel-alert-middle").css({display: "table-cell", verticalAlign: "middle"});
        $(".mainModel-alert-contentText").css({width: "80%", margin: "0 auto", lineHeight: "20px"});
        $(".mainModel-alert-submit").css({width: "100%", height: "40px"});
        $(".mainModel-alert-sure").css({
            padding: "0px 10px",
            height: "26px",
            display: "inline-block",
            lineHeight: "26px",
            textAlign: "center",
            fontFamily: "微软雅黑",
            fontSize: "14px",
            float: "right",
            backgroundColor: "#E5E5E5",
            marginRight: "15px",
            cursor: "pointer",
            marginTop: "10px"
        });
        $(".mainModel-alert-cancel").css({
            padding: "0px 10px",
            height: "26px",
            display: "inline-block",
            lineHeight: "26px",
            textAlign: "center",
            fontFamily: "微软雅黑",
            fontSize: "14px",
            float: "right",
            backgroundColor: "#E5E5E5",
            marginRight: "15px",
            cursor: "pointer",
            marginTop: "10px"
        });
        $(".mainModel-alert-other").css({
            padding: "0px 10px",
            height: "26px",
            display: "inline-block",
            lineHeight: "26px",
            textAlign: "center",
            fontFamily: "微软雅黑",
            fontSize: "14px",
            float: "right",
            backgroundColor: "#E5E5E5",
            marginRight: "15px",
            cursor: "pointer",
            marginTop: "10px"
        });
        var oMarginTop = $(".mainModel-alert-outframe").innerHeight() / 2;
        $(".mainModel-alert-outframe").css({marginTop: -oMarginTop});
        $('.mainModel-alert-cancel').hide();
        $('.mainModel-alert-other').hide();

        if (isCancel && isCancel != null && isCancel != "") {
            $('.mainModel-alert-cancel').show();
//				只有显示了取消才会有左右选择
            $(".mainModel-alert-submit").off("keydown");
            $(".mainModel-alert-submit").on("keydown", function (e) {
                e = e || window.event;
                p = e.target;
                var keyCode = e.keyCode ? e.keyCode : e.which ? e.which : e.charCode;
                if (keyCode == 37 || keyCode == 39) {
                    stopEvent(e);
                    if ($(p).hasClass("mainModel-alert-sure")) {
                        $('.mainModel-alert-cancel').focus();
                        $('.mainModel-alert-window').find("input[name=mainModelAlertSubmit]").val("mainModel-alert-cancel");
                    } else {
                        $('.mainModel-alert-sure').focus();
                        $('.mainModel-alert-window').find("input[name=mainModelAlertSubmit]").val("mainModel-alert-sure");
                    }
                }
            });
        }
        if (otherfunc && otherfunc != null && otherfunc != "") {
            $('.mainModel-alert-other').show();
            //只有显示了取消才会有左右选择
            $(".mainModel-alert-submit").off("keydown");
            $(".mainModel-alert-submit").on("keydown", function (e) {
                e = e || window.event;
                p = e.target;
                var keyCode = e.keyCode ? e.keyCode : e.which ? e.which : e.charCode;
                if (keyCode == 37 || keyCode == 39) {
                    stopEvent(e);
                    if ($(p).hasClass("mainModel-alert-sure")) {
                        $('.mainModel-alert-cancel').focus();
                        $('.mainModel-alert-window').find("input[name=mainModelAlertSubmit]").val("mainModel-alert-cancel");
                    } else if ($(p).hasClass("mainModel-alert-cancel")) {
                        $('.mainModel-alert-other').focus();
                        $('.mainModel-alert-window').find("input[name=mainModelAlertSubmit]").val("mainModel-alert-other");
                    } else if ($(p).hasClass("mainModel-alert-other")) {
                        $('.mainModel-alert-sure').focus();
                        $('.mainModel-alert-window').find("input[name=mainModelAlertSubmit]").val("mainModel-alert-sure");
                    }
                }
            });
        }

        $('.mainModel-alert-sure').focus();
        $('.mainModel-alert-window').find("input[name=mainModelAlertSubmit]").val("mainModel-alert-sure");

        //弹出框的拖拽
        $('.mainModel-alert-head').on('mousedown', function (event) {
            event.stopPropagation();
            var disX = 0;
            var disY = 0;
            disX = event.pageX - $('.mainModel-alert-outframe').position().left;
            disY = event.pageY - $('.mainModel-alert-outframe').position().top;
            $(document).on("mousemove", function (event) {
                var l = event.pageX - disX;
                var t = event.pageY - disY;
                if (l > $(window).width() - 220) {
                    l = $(window).width() - 220;
                } else if (l < 200) {
                    l = 200;
                }
                if (t > $(window).height() - $('.mainModel-alert-outframe').height() + 40) {
                    t = $(window).height() - $('.mainModel-alert-outframe').height() + 40;
                } else if (t < 50) {
                    t = 50;
                }
                $('.mainModel-alert-outframe').css({left: l});
                $('.mainModel-alert-outframe').css({top: t})
            });
            $('.mainModel-alert-outframe').on("mouseup", function () {
                $(document).off("mousemove");
                $('.mainModel-alert-outframe').off("mousedown");
                $('.mainModel-alert-head').releaseCapture && $('.mainModel-alert-head').releaseCapture();
            })
            $('.mainModel-alert-head').setCapture && $('.mainModel-alert-head').setCapture();
            return false;
        });

        function mainModelDocumentKeypress(e) {
            e = e || window.event;
            p = e.target;
            if (e.keyCode == 13) {
                stopEvent(e);
                mainModel.alertMessage.status = "N";

                if ($(p).hasClass("mainModel-alert-sure")) {
                    popup.remove();
                    if (objfunc && objfunc != null && objfunc != "" && typeof (objfunc) == "function") {
                        objfunc();
                    }
                    $(document).off("keydown", mainModelDocumentKeypress);
                } else if ($(p).hasClass("mainModel-alert-cancel")) {
                    popup.remove();
                    if (isCancel && isCancel != null && isCancel != "" && typeof (isCancel) == "function") {
                        isCancel();
                    }
                    $(document).off("keydown", mainModelDocumentKeypress);
                } else if ($(p).hasClass("mainModel-alert-other")) {
                    popup.remove();
                    if (otherfunc && otherfunc != null && otherfunc != "" && typeof (otherfunc) == "function") {
                        otherfunc();
                    }
                    $(document).off("keydown", mainModelDocumentKeypress);
                } else {
                    if ($('.mainModel-alert-window').find("input[name=mainModelAlertSubmit]").val() != "") {
                        $("." + $('.mainModel-alert-window').find("input[name=mainModelAlertSubmit]").val()).focus();
                    } else {
                        popup.remove();
                        $(document).off("keydown", mainModelDocumentKeypress);
                    }
                }
            }
        }

        $(document).on("keydown", mainModelDocumentKeypress);
    }

    function stopEvent(evt) {
        var evt = evt || window.event;
        if (evt.preventDefault) {
            evt.preventDefault();
        } else {
            evt.returnValue = false;
        }
    }

//		参数说明：graphtitle 曲线图描述，legenddata：多条曲线图描述，
//		xvalue：x轴上的值，yvalue：y轴上的值可以是二位数组行数和legenddata一致，列数和xvalue：一致,type:代表是什么类型的图表 line 曲线图  bar 折线图,useobj 本地展示数据框
    mainModel.drawgraph = function (platformmngStyle, graphtitle, legenddata, xvalue, yvalue, smooth, step, type, useobj) {
        var jquerytojs = $(".platformmng-relaceModel")[0];
        //如果传入展示对象，则使用传入的对象
        if (useobj) {
            jquerytojs = useobj[0];
        }
        var myChart = echarts.init(jquerytojs);
        var option = {
            title: {text: graphtitle},
            tooltip: {trigger: 'axis'},
            legend: {data: legenddata},
            xAxis: {
                type: 'category',
                axisLabel: {
                    interval: 0,
                    rotate: 45,
                    margin: 2,
                    textStyle: {
                        color: "#222"
                    }
                },
                boundaryGap: false,
                data: xvalue
            },
            yAxis: {type: 'value'},
            series: []
        };
        var optionseries = [];
        for (var i = 0; i < legenddata.length; i++) {
            optionseries.push(
                {
                    name: legenddata[i],
                    type: type,
                    step: step,
                    smooth: smooth,
                    data: yvalue[i]
                }
            );
        }
        option.series = optionseries;
        myChart.setOption(option);
        //如果不传入展示对象，则绑定弹出框事件
        if (!useobj) {
            $(".platformmng-window-position").css({
                display: "block",
                left: platformmngStyle.oLeft,
                top: platformmngStyle.oTop,
                width: platformmngStyle.oWidth,
                height: "auto"
            });
            $(".platformmng-close").css({display: "block"});
            $(".platformmng-relaceModel").css({width: platformmngStyle.oWidth, height: platformmngStyle.oHeight});

            $(".platformmng-close").off("click");
            $(".platformmng-close").on("click", function () {
                $('.platformmng-window-position').css({display: "none"});
                $('.platformmng-window-position').off("keydown");
                $('.platformmng-window-position').find(".platformmng-window-move").text("");
                $('.platformmng-window-position').find(".platformmng-relaceModel").html("").removeAttr("style");
            });
        }
    }

    //去掉alert的网址方式，但不够完善
    mainModel.alert = function (name) {
        var iframe = document.createElement("IFRAME");
        iframe.style.display = "none";
        iframe.setAttribute("src", 'data:text/plain,');
        document.documentElement.appendChild(iframe);
        window.frames[0].window.alert(name);
        iframe.parentNode.removeChild(iframe);
    }

    //将base64转化blob
    mainModel.convertBase64UrlToBlob = function (urlData) {
        var bytes = window.atob(urlData.split(',')[1]);        //去掉url的头，并转换为byte  
        //处理异常,将ascii码小于0的转换为大于0  
        var ab = new ArrayBuffer(bytes.length);
        var ia = new Uint8Array(ab);
        for (var i = 0; i < bytes.length; i++) {
            ia[i] = bytes.charCodeAt(i);
        }
        return new Blob([ab], {type: 'image/png'});
    }

//		将图片转base64：图片url，回调方法
    mainModel.convertImgToBase64URL = function (url, callback, outputFormat) {
        var img = new Image();
        img.crossOrigin = 'Anonymous';
        img.onload = function () {
            var canvas = document.createElement('CANVAS'),
                ctx = canvas.getContext('2d'), dataURL;
            canvas.height = img.height;
            canvas.width = img.width;
            ctx.drawImage(img, 0, 0);
            dataURL = canvas.toDataURL(outputFormat);
            callback(dataURL);
            canvas = null;
        };
        img.src = url;
    }
    //drag 拖拽谁   obj 移动的对象
    mainModel.drag = function (drag, obj, movefield) {
//			$(drag).bind('mousedown',function(event){
//				event.stopPropagation();
//				var disX=0;
//				var disY=0;
//				disX=event.pageX-$(obj).position().left;
//				disY=event.pageY-$(obj).position().top;
//				$(document).mousemove(function(event){
//					var l=event.pageX-disX;
//					var t=event.pageY-disY;
//					if(l>$(window).width()-$(obj).width()){
//						l=$(window).width()-$(obj).width();
//					}else if(l<0){
//						l=0;
//					}
//					if(t>$(window).height()-$(obj).height()-10){
//						t=$(window).height()-$(obj).height()-10;
//					}else if(t<0){
//						t=0;
//					}
//					$(obj).css({left:l});
//					$(obj).css({top:t})
//				});
//				$(document).mouseup(function(){
//					$(document).unbind();
//					$(obj).releaseCapture&&$(obj).releaseCapture();
//				})
//				$(drag).setCapture&&$(drag).setCapture();
//				return false;
//			});


        $(drag).on("mousedown", function (event) {
//				iframe 时拖动去掉部分属性
            if ($(obj).find("iframe").length > 0) {
                $(obj).find("iframe").css({pointerEvents: "none"});
            }

            if (!($(drag).hasClass("platformmng-window-close")) && (!movefield || movefield == null || movefield == "")) {
                movefield = ".platformmng-content-right";
            }

            event.stopPropagation();
            var disX = event.pageX;//初始x点
            var disY = event.pageY;//初始y点
            var dragX = $(drag).position().left;//拖动条div原始left
            var dragY = $(drag).position().top;//拖动条div原始top
            var objX = $(obj).position().left;//内容div原始left
            var objY = $(obj).position().top;//内容div原始top

            var windowW = $(window).width();
            var windowH = $(window).height();

            var movedistanceX = 0;
            var movedistanceY = 0;

            $(document).on("mousemove", function (event) {
                movedistanceX = event.pageX - disX;
                movedistanceY = event.pageY - disY;
                if (movefield && movefield != null) {
                    var movefieldoffsetright = windowW - ($(movefield)[0].offsetLeft + $(movefield).width());
                    var movefieldoffsetbottom = windowH - ($(movefield)[0].offsetTop + $(movefield).height());
                    if (movedistanceX < 0) {
                        if (Math.abs(movedistanceX) > (disX - $(movefield)[0].offsetLeft)) {
                            movedistanceX = -((disX - $(movefield)[0].offsetLeft));
                        }
                    } else if (movedistanceX > (windowW - disX - movefieldoffsetright) - 20) {
                        movedistanceX = (windowW - disX - movefieldoffsetright) - 20;
                    }
                    if (movedistanceY < 0) {
                        if (Math.abs(movedistanceY) > disY - 80) {
                            movedistanceY = -(disY - 80);
                        }
                    } else if (movedistanceY > (windowH - disY - movefieldoffsetbottom) - 20) {
                        movedistanceY = (windowH - disY - movefieldoffsetbottom) - 20;
                    }
                } else {
                    if (movedistanceX < 0) {
                        if (Math.abs(movedistanceX) > disX - 20) {
                            movedistanceX = -(disX - 20);
                        }
                    } else if (movedistanceX > windowW - disX - 20) {
                        movedistanceX = windowW - disX - 20;
                    }
                    if (movedistanceY < 0) {
                        if (Math.abs(movedistanceY) > disY - 20) {
                            movedistanceY = -(disY - 20);
                        }
                    } else if (movedistanceY > windowH - disY - 20) {
                        movedistanceY = windowH - disY - 20;
                    }
                }
                $(obj).css({left: objX + movedistanceX});
                $(obj).css({top: objY + movedistanceY})
            });
            $(document).on("mouseup", function () {
                $(document).off("mousemove");
                $(document).off("mouseup");
                $(drag).releaseCapture && $(drag).releaseCapture();
                $(obj).releaseCapture && $(obj).releaseCapture();
//					iframe 回写部分属性
                if ($(obj).find("iframe").length > 0) {
                    $(obj).find("iframe").css({pointerEvents: "auto"});
                }
            })
            $(drag).setCapture && $(drag).setCapture();
            $(obj).setCapture && $(obj).setCapture();
            return false;
        })
    }
    //drag 拖拽谁   obj 移动的对象
    mainModel.dragmoveT = function (drag, obj) {
        $(drag).on("mousedown", function (event) {
            event.stopPropagation();
            var disY = event.pageY;//初始y点
            var dragY = $(drag).position().top;//拖动条div原始top
            var objY = $(obj).position().top;//内容div原始top

            var windowH = $(window).height();

            var movedistanceX = 0;

            $(document).on("mousemove", function (event) {
                movedistanceY = event.pageY - disY;
                var endpointY = objY + movedistanceY;
                if (movefield && movefield != null) {
                    $(obj).css({top: endpointY})
                    if (endpointY < 0) {
                        $(obj).css({top: "10px"});
                    } else if (endpointY > ($(movefield).height() - $(obj).height())) {
                        $(obj).css({top: ($(movefield).height() - $(obj).height()) + "px"});
                    }
                } else {
                    if (movedistanceY < 0) {
                        if (Math.abs(movedistanceY) > disY - $(obj).height()) {
                            movedistanceY = -(disY - $(obj).height());
                        }
                    } else if (movedistanceY > windowH - disY - $(obj).height()) {
                        movedistanceY = windowH - disY - $(obj).height();
                    }
                    $(obj).css({top: objY + movedistanceY})
                }
            });
            $(document).on("mouseup", function () {
                $(document).off("mousemove");
                $(document).off("mouseup");
                $(drag).releaseCapture && $(drag).releaseCapture();
                $(obj).releaseCapture && $(obj).releaseCapture();
            })
            $(drag).setCapture && $(drag).setCapture();
            $(obj).setCapture && $(obj).setCapture();
            return false;
        })
    }
    mainModel.getlogo = function () {
        return "/public/saas/sam/admin/image/logored.png";
    };
    //公共辅助按钮获取方法
    mainModel.getAssisModelInfo = function (sendobj) {
        var backobj = {};
        backobj.modelName = sendobj.assisname.assisname;
        backobj.data = sendobj.assisname;
        return backobj;
    };
    //默认辅助按钮
    mainModel.getAssisWindow = function (sendobj, args, Inpbefore, pTop, listAttr, Inpafter, ChangeImg, selectbackfunc) {
        $('.platformmng-window-position').find(".platformmng-window-move").text("");
        $(".platformmng-relaceModel").removeAttr("style");
        var backobj = {};
        if (sendobj && sendobj.assisname && sendobj.assisname != null && sendobj.assisname != "") {
            backobj = mainModel.getAssisModelInfo(sendobj);
        } else {
            backobj = args.getAssisModelInfo(sendobj);
        }
//			console.log(backobj)
        if (backobj && backobj.modelName && backobj.modelName !== "") {
            backobj.resource = "getAssisModelInfo";
            backobj.id = "normal";
            backobj.elem = '.platformmng-relaceModel';

            if ((!selectbackfunc || selectbackfunc == "" || selectbackfunc == null) && (backobj.data.backstrfunc)) {
                selectbackfunc = backobj.data.backstrfunc;
            }

            if (backobj.data && backobj.data != "") {
                $.extend(backobj.data, {
                    "paraReset": "Y",
                    assisdiv: $(".platformmng-window-position"),
                    resource: Inpbefore,
                    listAttr: listAttr,
                    Inpafter: Inpafter,
                    resourceImg: ChangeImg,
                    backstrfunc: selectbackfunc
                });
            } else {
                backobj.data = {
                    "paraReset": "Y",
                    assisdiv: $(".platformmng-window-position"),
                    resource: Inpbefore,
                    listAttr: listAttr,
                    Inpafter: Inpafter,
                    resourceImg: ChangeImg,
                    backstrfunc: selectbackfunc
                };
            }

            $(".platformmng-relaceModel").attr("class", "platformmng-relaceModel " + backobj.modelName);
            $(".platformmng-relaceModel").attr("modelalias", backobj.modelName + Math.round(Math.random() * 1000));

            swModel.toModelReplace(backobj);
            backobj.data.oLeft = $(".platformmng-content-left").offset().left + $(".platformmng-content-left").width() + 10;
            $(".platformmng-window-position").css({
                top: pTop,
                display: "block",
                width: backobj.data.oWidth,
                height: backobj.data.oHeight,
                left: backobj.data.oLeft
            });
            $(".platformmng-close,.platformmng-window-close").css({display: "block"});

            $(".platformmng-relaceModel").filter(function (i, obj) {
                $(obj).data("curSwModelLoaded", true);
            });
            $(".platformmng-close").off("click");
            $(".platformmng-close").on("click", function () {
                $('.platformmng-window-position').css({display: "none"});
                $('.platformmng-window-position').off("keydown");
                $('.platformmng-window-position').find(".platformmng-window-move").text("");
                $('.platformmng-window-position').find(".platformmng-relaceModel").html("");
                if (Inpbefore) {
                    Inpbefore.removeClass("showdatagrid-isopenassist");
                    Inpbefore.focus();
                }
            })
        }
    }
    //第二层辅助按钮
    mainModel.getAssisWindowtwo = function (sendobj, args, Inpbefore, pTop, listAttr, Inpafter, ChangeImg, selectbackfunc) {
        $('.platformmng-windowtwo-position').find(".platformmng-windowtwo-move").text("");
        $(".platformmng-relaceModeltwo").removeAttr("style");
        var backobj = {};
        if (sendobj && sendobj.assisname && sendobj.assisname != null && sendobj.assisname != "") {
            backobj = mainModel.getAssisModelInfo(sendobj);
        } else {
            backobj = args.getAssisModelInfo(sendobj);
        }
        if (backobj && backobj.modelName && backobj.modelName !== "") {
            backobj.resource = "getAssisModelInfo";
            backobj.id = "normal";
            backobj.elem = '.platformmng-relaceModeltwo';

            if ((!selectbackfunc || selectbackfunc == "" || selectbackfunc == null) && (backobj.data.backstrfunc)) {
                selectbackfunc = backobj.data.backstrfunc;
            }

            if (backobj.data && backobj.data != "") {
                $.extend(backobj.data, {
                    "paraReset": "Y",
                    assisdiv: $(".platformmng-windowtwo-position"),
                    resource: Inpbefore,
                    listAttr: listAttr,
                    Inpafter: Inpafter,
                    resourceImg: ChangeImg,
                    backstrfunc: selectbackfunc
                });
            } else {
                backobj.data = {
                    "paraReset": "Y",
                    assisdiv: $(".platformmng-windowtwo-position"),
                    resource: Inpbefore,
                    listAttr: listAttr,
                    Inpafter: Inpafter,
                    resourceImg: ChangeImg,
                    backstrfunc: selectbackfunc
                };
            }

            $(".platformmng-relaceModeltwo").attr("class", "platformmng-relaceModeltwo " + backobj.modelName);
            $(".platformmng-relaceModeltwo").attr("modelalias", backobj.modelName + Math.round(Math.random() * 1000));

            swModel.toModelReplace(backobj);
            backobj.data.oLeft = $(".platformmng-content-left").offset().left + $(".platformmng-content-left").width() + 20;
            $(".platformmng-windowtwo-position").css({
                top: pTop,
                display: "block",
                width: backobj.data.oWidth,
                height: backobj.data.oHeight,
                left: backobj.data.oLeft
            });
            $(".platformmng-closetwo,.platformmng-windowtwo-close").css({display: "block"});

            $(".platformmng-relaceModeltwo").filter(function (i, obj) {
                $(obj).data("curSwModelLoaded", true);
            });
            $(".platformmng-closetwo").off("click");
            $(".platformmng-closetwo").on("click", function () {
                $('.platformmng-windowtwo-position').css({display: "none"});
                $('.platformmng-windowtwo-position').off("keydown");
                $('.platformmng-windowtwo-position').find(".platformmng-windowtwo-move").text("");
                $('.platformmng-windowtwo-position').find(".platformmngtwo-relaceModel").html("");
                if (Inpbefore) {
                    Inpbefore.removeClass("showdatagrid-isopenassist");
                    Inpbefore.focus();
                }
            })
        }
    }
//		错误对应描述
    var ajaxerrorcodemsg = {
        "403": "功能不可用或者没有功能或子模块权限，请找管理员",
        "9009": "无权操作！",
        "8991": "登录已失效，请重新登录！",
        "8990": "登录已失效，请重新登录！",
        "8989": "请输入正确地址",
    };
    mainModel.ajaxerror = function (data, divobj) {
        var r = {};
        if (data.responseText && data.responseText != "") {
            r = JSON.parse(data.responseText);
        } else {
            r.status = 500;
        }
        switch (r.status) {
            case 8989:
                mainModel.skipPage({'target': loginurl});
                break;
            case 8990:
                if (!r.message || r.message == null || r.message == "") {
                    r.message = ajaxerrorcodemsg[r.status];
                }
                mainModel.alertMessage(r.message, function () {
                    mainModel.skipPage({'target': loginurl});
                });
                break;
            case 8991:
                mainModel.skipPage({'target': loginurl});
                break;
            case 403:
                if (!r.message || r.message == null || r.message == "") {
                    r.message = ajaxerrorcodemsg[r.status];
                }
                mainModel.alertMessage(r.message, function () {
                    if (divobj) {
                        divobj.html(r.message);
                        if ($(".platformmng-load-shadow").length > 0) {
                            $(".platformmng-load-shadow").css("display: block;");
                        }
                    }
                });
                break;
            case 500:
                //mainModel.skipPage({'target':loginurl});
                break;
            default:
                console.log("other error");
        }
    }

    mainModel.Imgtoshow = function (listObj) {
        listObj.on("click", function (e) {
            var _this = $(this);
            e.stopPropagation();
            var imgSrc = _this.attr("src");
            var showImg = $("<div><img src='' class='mainModel-showImg' /></div>");
            showImg.appendTo($('body'));
            $('.mainModel-showImg').attr("src", imgSrc);

            bindTdEvent.getImageSize(_this, "Y");

            var oWidth = $('.mainModel-showImg').width();
            var oHeight = $('.mainModel-showImg').height();
            $('.mainModel-showImg').css({
                marginTop: -oHeight / 2,
                marginLeft: -oWidth / 2,
                zIndex: 10,
                position: "absolute",
                top: "50%",
                left: "50%"
            });
            $(document).off('mousedown', removeshowimage);
            $(document).on('mousedown', removeshowimage);

            function removeshowimage() {
                $('.mainModel-showImg').remove();
                $(document).off('mousedown', removeshowimage);
            }
        });
    }
    mainModel.ShowImgSrc = function (src) {
        var showImg = $("<div><img src='' class='mainModel-showImg' /></div>");
        showImg.appendTo($('body'));
        $('.mainModel-showImg').attr("src", src);

        var oWidth = $('.mainModel-showImg').width();
        var oHeight = $('.mainModel-showImg').height();
        $('.mainModel-showImg').css({
            marginTop: -oHeight / 2,
            marginLeft: -oWidth / 2,
            zIndex: 10,
            position: "absolute",
            top: "50%",
            left: "50%"
        });
        $(document).off('mousedown', removeshowimage);
        $(document).on('mousedown', removeshowimage);

        function removeshowimage() {
            $('.mainModel-showImg').remove();
            $(document).off('mousedown', removeshowimage);
        }
    }
    //获取打印模板的公共方法
    mainModel.publicprinttemplatefunc = function (printcode, printfunc) {
        $.ajax({
            type: "post",
            url: "/saas/funcAssis/showdatarowsdefine/getButtonTemplate",
            data: {
                printcode: printcode,
            },
            success: function (data) {
                printfunc(data);
            },
            error: function (data) {
                mainModel.ajaxerror(data, "");
            }
        });
    }
//		获得系统参数  放入到 jsconfig 中
    var urlsyspara = "/saas/sam/mainModel/getSysPara";
    $.ajax({
        url: urlsyspara,
        type: "post",
        success: function (data) {
            //金额保留位数
            jsconfig.amt = data.amt;
            //数量保留位数
            jsconfig.qty = data.qty;
            //单价保留位数
            jsconfig.price = data.price;
        },
        error: function (data) {
            console.log(data);
        }
    });
//		-------------------------------------------页面多选翻页，处理dom和json变量begin----------------------------------------------------------------
    var checkboxsselectedfunc = window.checkboxsselectedfunc = checkboxsselectedfunc || function () {
    };
    /**
     * 展示数据默认选中
     * tbody : tbody 页面展示当前用到的tbody
     * headcheckbox : 当前操作页面头部选中框，如果是多个自己指定
     * field : 根据tbody上展示数据哪一列属性值对比
     * optfield : tbody上那一列的复选框进行选种
     * selecteditemjson : 存储数据的json 例如 {field1:"",field2:""....};在这个方法只是为了查找对比选中。
     * */
    checkboxsselectedfunc.prototype.displaydatachecked = function (tbody, headcheckbox, field, optfield, selecteditemjson) {
        tbody.find("tr").each(function (ind, obj) {
            var ischecked = false;
            var fieldtext = $(obj).find(`td[field=${field}]`).text();
            if (selecteditemjson.hasOwnProperty(fieldtext)) {
                ischecked = true;
            }
            ;
            $(obj).find(`input[name=${optfield}]`).prop("checked", ischecked);
        });
        if (tbody.children("tr").length > 0 && (tbody.find(`input[name=${optfield}]`).filter(':checked').length == tbody.children("tr").length)) {
            headcheckbox.prop("checked", true);
        } else {
            headcheckbox.prop("checked", false);
        }
        ;
    };
    /**
     * 单挑选择
     * childcheckbox : tbody明细上那一列上的复选框指定
     * field : 根据tbody上展示数据哪一列属性值对比
     * fieldtext : 有可能会需要多列值的返回，可不传，例如assisItemtype 需要itemtypecoe和itemtypename,所以增加了一个field 就是 itemtypecode ; fieldtext就是itemtypename;
     * selecteditemjson : 存储数据的json 例如 {field1:"fieldtext1",field2:"fieldtext2"....};也就是{itemtypecode1:itemtypename1......};在这个方法是为了存储，操作需要改变这个对象
     * */
    checkboxsselectedfunc.prototype.singlecheckfunc = function (childcheckbox, field, fieldtext, selecteditemjson) {
        childcheckbox.on("click", function () {
            var fieldcode = $(this).closest("tr").find(`td[field=${field}]`).text();
            var fielddesc = "";
            if (fieldtext && fieldtext != "") {
                fielddesc = $(this).closest("tr").find(`td[field=${fieldtext}]`).text();
            }
            ;
            if ($(this).is(":checked")) {
                selecteditemjson[fieldcode] = fielddesc;
            } else {
                delete selecteditemjson[fieldcode];
            }
        });
    };
    /**
     * 头部复选框选择
     * headcheckbox : 当前操作页面头部选中框，如果是多个自己指定
     * tbody : tbody 当前操作页面用到的tbody
     * field : 根据tbody上展示数据哪一列属性值对比
     * fieldtext : 有可能会需要多列值的返回，可不传，例如assisItemtype 需要itemtypecoe和itemtypename,所以增加了一个field 就是 itemtypecode ; fieldtext就是itemtypename;
     * selecteditemjson : 存储数据的json 例如 {field1:"fieldtext1",field2:"fieldtext2"....};也就是{itemtypecode1:itemtypename1......};在这个方法是为了存储，操作需要改变这个对象
     * */
    checkboxsselectedfunc.prototype.headcheckedfunc = function (headcheckbox, tbody, field, fieldtext, selecteditemjson) {
        var checkedstatus = headcheckbox.is(":checked");
        tbody.children("tr").each(function (ind, obj) {
            var fieldcode = $(obj).find(`td[field=${field}]`).text();
            var fielddesc = "";
            if (fieldtext && fieldtext != "") {
                fielddesc = $(obj).find(`td[field=${fieldtext}]`).text();
            }
            ;
            if (checkedstatus) {
                selecteditemjson[fieldcode] = fielddesc;
            } else {
                delete selecteditemjson[fieldcode];
            }
            ;
        });
    };
    /**
     * 传入json对象，返回以jsonkey为值拼接的字符串。
     * 传入参数 selecteditemjson ： 选中数据某一个属性值产生的json对象。
     * */
    checkboxsselectedfunc.prototype.backitem = function (selecteditemjson) {
        var backcode = "";//返回对象第一个值；一般是code
        var backdesc = "";//返回对象第二个值；一般是描述
        $.each(selecteditemjson, function (childcode, childdesc) {
            backcode = backcode + childcode + ",";
            backdesc = backdesc + childdesc + ",";
        });
        if (backcode.length > 0) {
            backcode = backcode.substring(0, backcode.length - 1);
            backdesc = backdesc.substring(0, backdesc.length - 1);
        }
        ;
        return {
            backcode: backcode,
            backdesc: backdesc,
            selecteditemjson: selecteditemjson
        };
    };
//		-------------------------------------------页面多选翻页，处理dom和json变量end----------------------------------------------------------------		
    //mainModel.getStringJson('[{"listcode":"SubsysFlag","code":"A","value":"WEB","isenabled":"Y","id":2},{"listcode":"SubsysFlag","code":"B","value":"WX","isenabled":"Y","id":13}]','code,value');
    window.mainModel = mainModel;
})(window);
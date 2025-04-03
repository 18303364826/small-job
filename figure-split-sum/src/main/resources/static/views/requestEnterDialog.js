/*
 * 先加载swModel对象，再加载此文件
 */
(function (window, undefined) {
    if (window.swModel === null) {
        console.error("swModel not load");
        return;
    }
    var srcStr = swModel.getModelJsPath("/requestEnter/js/requestEnterDialog.js");
    var url = srcStr + "/requestEnter/html/requestEnterDialog.html";

    var requestEnterDialog = {};
    requestEnterDialog.para = {
        sort: "id",
        order: "asc",
        id: "",
        itemcode: "",
        requestno: "",
        level: "",
        reqcompdate: "",
        reqdate: "",
        requesttitle: "",
        erprequestno: "",
        requestdetails: "",
        requesttype: "",
        onlinedoc: "",
        testusercode: "",
        devmanagercodes: "",
        devmanagernames: "",
        requeststate: "",
        uiusercode: "",
        uievaluateworktime: "",
        evaluateworktime: "",
        submitdept: "",
        submituser: "",
        modelcode: "",
        attribute: "",
        auditinfo: "",
        auditstate: "",
    };
    let attachments = [];
    requestEnterDialog.oprationstatus = "";//
    requestEnterDialog.requestid = "";
    requestEnterDialog.lastPageList = [];
    requestEnterDialog.notAuditList = [];
    requestEnterDialog.initAuditList = [];
    requestEnterDialog.requestIdList = [];
    requestEnterDialog.isTestManager = "";
    requestEnterDialog.searchtoolbar = {modelName: "requestEnterDialog"};
    // 在文件顶部定义具名处理函数
    // let keydownHandler = null;
    /*
     * 初始化方法
     */
    requestEnterDialog.init = function (insertNode) {
        if (insertNode === null || $(insertNode).length === 0) {
            return this;
        }
        var curModel = $(insertNode);
        console.log("come in " + "requestEnterDialog" + " init");
        curModel.load(url, function () {
            inner_inin(curModel);

            /*// 移除旧的监听器（如果存在）
            if (keydownHandler) {
                document.removeEventListener("keydown", keydownHandler);
            }
            // 定义新的处理函数
            keydownHandler = function (event) {
                if (event.key === "ArrowLeft") {
                    console.log("左箭头被按下");
                    if (requestEnterDialog.isTestManager === "t") {
                        requestEnterDialog.lastAuditRequest();
                    } else {
                        requestEnterDialog.lastRequest();
                    }
                } else if (event.key === "ArrowRight") {
                    console.log("右箭头被按下");
                    if (requestEnterDialog.isTestManager === "t") {
                        requestEnterDialog.nextAuditRequest();
                    } else {
                        requestEnterDialog.nextRequest();
                    }
                }
            };
            // 添加新监听器
            document.addEventListener("keydown", keydownHandler);*/

            //启用弹框中的输入框,以及点击事件
            requestEnterDialog.enableInput();
        });
        return this;
    };
    requestEnterDialog.domain = swModel.wxDomainFun();

    /*
     * 将cart对象合并到swModel上,做为swModel的一个属性
     */
    function inner_inin(curModel) {
        var E = window.wangEditor;
        var editor = new E('#requestEnterDialog-div3');
        editor.customConfig.uploadImgShowBase64 = true;   // 使用 base64 保存图片
        editor.create();

        // 获取使用到的元素
        var requestEnterDialogContainer = document.getElementById('requestEnterDialog-container');
        var requestEnterDialogDiv3 = document.getElementById('requestEnterDialog-div3');
        var requestEnterDialogCover = document.getElementById('requestEnterDialog-cover');
        var requestEnterDialogContainerbox = document.getElementById('requestEnterDialog-containerbox');
        var btn = document.getElementById('requestEnterDialog-btn');

        // 全屏事件
        function doFullScreen() {
            requestEnterDialogCover.style.display = 'block';
            requestEnterDialogDiv3.style.height = '100' + '%';
            requestEnterDialogDiv3.children[1].style.height = '94' + '%';
            requestEnterDialogCover.appendChild(requestEnterDialogContainer);
            requestEnterDialogCover.appendChild(requestEnterDialogDiv3)
        }

        // 退出全屏事件
        function unDoFullScreen() {
            requestEnterDialogContainerbox.appendChild(requestEnterDialogContainer)
            requestEnterDialogContainerbox.appendChild(requestEnterDialogDiv3)
            requestEnterDialogDiv3.style.height = '200px';
            requestEnterDialogCover.style.display = 'none'
        }

        // 是否是全屏的标志
        var isFullScreen = false

        // 点击事件
        var requestEnterDialogBtn = document.getElementById('requestEnterDialog-btn');
        requestEnterDialogBtn.addEventListener('click', function () {
            if (isFullScreen) {
                $(this).text("全屏");
                isFullScreen = false
                unDoFullScreen()
            } else {
                $(this).text("退出全屏");
                isFullScreen = true
                doFullScreen()
            }
        }, false);

        // 进入只读视图（预览模式）
        function enterPreviewMode() {
            editor.$textElem.attr('contenteditable', false);
        }

        // 退出只读视图（编辑模式）
        function exitPreviewMode() {
            editor.$textElem.attr('contenteditable', true);
        }

        $.extend(requestEnterDialog.searchtoolbar, {
            "search": [], "heighsearch": [], "nomalMenu": [], "menu": [], getAssisModelInfo: getAssisModelInfo
        });

        var colselectArr = {};
        $.ajax({
            type: "post",
            url: "/saas/func/requestEnter/initDialog",
            success: function (data) {
                colselectArr.itemList = JSON.parse(data.itemList);
                colselectArr.modelList = JSON.parse(data.modelList);
                colselectArr.getTaskLevelList = JSON.parse(data.getTaskLevelList);
                colselectArr.getRequestTypeList = JSON.parse(data.getRequestTypeList);
                colselectArr.attributeList = JSON.parse(data.attributeList);
                colselectArr.getSelectedTestUserList = JSON.parse(data.getSelectedTestUserList);
                colselectArr.devmanageruserlist = JSON.parse(data.devmanageruserlist);
                colselectArr.uiuserlist = JSON.parse(data.uiuserlist);
                //登录用户是否为开发人员 isdevuser(t: 是; f: 否)
                colselectArr.isdevuser = data.isdevuser;
                // 在原始数据的基础上添加一个空选项
                colselectArr.getSelectedTestUserList.unshift({code: '', value: ''});
                colselectArr.getRequestTypeList.unshift({code: '', value: ''});
                colselectArr.attributeList.unshift({code: '', value: ''});
                colselectArr.devmanageruserlist.unshift({code: '', value: ''});
                colselectArr.itemList.unshift({code: '', value: ''});
                colselectArr.modelList.unshift({code: '', value: ''});
                colselectArr.uiuserlist.unshift({code: '', value: ''});
                requestEnterDialog.initAuditList  = data.notAuditList;
                requestEnterDialog.isTestManager = data.isTestManager;
                requestEnterDialog.requestIdList = data.requestIdList;
                initData(colselectArr);
            }, error: function (data) {
                mainModel.ajaxerror(data, curModel);
            }
        });

//    	初始化自己条件和按钮end
//      数据start
//      1:head
        var tbody;
        var modelalias;
        requestEnterDialog.headvaluetype = {
            "reqcompdate": [{"v_type": "v_date", "v_message": "输入的日期格式不正确，格式：yyyy-mm-dd", "v_reg": ""}]
        };
        var headList = [];

        if (!(requestEnterDialog.para.id === '' || requestEnterDialog.para.id === null || requestEnterDialog.para.id === undefined
            //如果需求状态为录入中,新需求,回显附件
            || (requestEnterDialog.para.requeststate !== 'S1' && requestEnterDialog.para.requeststate !== 'S2'))) {
            //是否显示正在加载数据
            if (swModel["platformmng"]) {
                swModel["platformmng"].showloadimg("block");
            }
            $.ajax({
                type: "post",
                url: "/saas/func/requestEnter/getAttachmentname",
                data: {id: requestEnterDialog.para.id},
                success: function (data) {
                    //是否显示正在加载数据
                    if (swModel["platformmng"]) {
                        swModel["platformmng"].showloadimg("none");
                    }
                    var htm = '';
                    if (data) {
                        attachments = JSON.parse(data);
                        if (attachments.length !== 0) {
                            $.each(attachments, function (ind, obj) {
                                let isuploaduser = obj.isuploaduser;
                                let filename = obj.filename.substring(0, 5) + "...";
                                htm += '<li>';
                                htm += '<span class="requestEnterDialogName">' + filename + '</span>';

                                // isuploaduser为'f'时按钮禁用
                                if (isuploaduser === 'f') {
                                    htm += '<button class="requestEnterDialogDelete disabled" value="' + ind + '" fileurl="' + obj.fileurl + '" disabled>删除</button>';
                                } else {
                                    htm += '<button class="requestEnterDialogDelete" value="' + ind + '" fileurl="' + obj.fileurl + '">删除</button>';
                                }

                                htm += '</li>';
                            });
                        }

                    }
                    htm += '上传文件不得大于20Mb';
                    $(".requestEnterDialogListBox").html(htm);
                },
                error: function (data) {
                    //是否显示正在加载数据
                    if (swModel["platformmng"]) {
                        swModel["platformmng"].showloadimg("none");
                    }
                    mainModel.ajaxerror(data, curModel);
                }
            });
        }

        //把自定义的colselect改成从数据库获取的方法
        function initData(colselectArr) {
            if (colselectArr.isdevuser === 't') {
                curModel.find('.evaluateworktime').css("display", "block");
                curModel.find('.uiusercode').css("display", "none");
            } else {
                curModel.find('.evaluateworktime').css("display", "none");
                curModel.find('.uiusercode').css("display", "block");
            }
            if (requestEnterDialog.para.id === '' || requestEnterDialog.para.id === null || requestEnterDialog.para.id === undefined) {
                $(".requestEnterDialognew").text('新增');
                curModel.find(".requestEnterDialog-auditBox").css("display", "none");
                curModel.find(".requestEnterDialog-ulList").find(".requestEnterDialog-reqcompdate").val(GetDateStr(0));//GetDateStr(-1)
                curModel.find(".requestEnterDialog-ulList").find(".requestEnterDialog-reqdate").val(GetDateStr(0));//GetDateStr(-1)
                curModel.find(".requestEnterDialog-requestno").val("");
                //需求类型
                var htm3 = '';
                $.each(colselectArr.getRequestTypeList, function (ind, obj) {
                    htm3 += '<option value="' + obj.code + '">' + obj.value + '</option>';
                })
                $(".requestEnterDialog-requesttype").html(htm3);
                $.each(colselectArr.getRequestTypeList, function (ind, obj) {//优先级
                    $(".requestEnterDialog-requesttype").val(colselectArr.getRequestTypeList[0].code);
                });

                //需求属性
                var htm9 = '';
                $.each(colselectArr.attributeList, function (ind, obj) {
                    htm9 += '<option value="' + obj.code + '">' + obj.value + '</option>';
                })
                $(".requestEnterDialog-attribute").html(htm9);
                $.each(colselectArr.attributeList, function (ind, obj) {//优先级
                    $(".requestEnterDialog-attribute").val(colselectArr.attributeList[0].code);
                });


                var htm4 = '';//测试人员
                $.each(colselectArr.getSelectedTestUserList, function (ind, obj) {
                    htm4 += '<option value="' + obj.code + '">' + obj.value + '</option>';
                })
                $(".requestEnterDialog-testusercode").html(htm4);
                $.each(colselectArr.getSelectedTestUserList, function (ind, obj) {//优先级
                    $(".requestEnterDialog-testusercode").val(colselectArr.getSelectedTestUserList[0].code);
                });

                var htm7 = '';//UI人员
                $.each(colselectArr.uiuserlist, function (ind, obj) {
                    htm7 += '<option value="' + obj.code + '">' + obj.value + '</option>';
                })
                $(".requestEnterDialog-uiusercode").html(htm7);
                $.each(colselectArr.uiuserlist, function (ind, obj) {//优先级
                    $(".requestEnterDialog-uiusercode").val(colselectArr.uiuserlist[0].code);
                });
            } else {
                $(".requestEnterDialognew").text("修改 - " + requestEnterDialog.para.requestno);
                if (requestEnterDialog.lastPageList.length === 0 && requestEnterDialog.isTestManager === "t") {
                    curModel.find(".requestEnterDialog-lastbutton").css({
                        "background-color": "#ccc",
                        "color": "#999",
                        "cursor": "not-allowed"
                    }).prop("disabled", true);
                }
                //展示右侧审批div
                curModel.find(".requestEnterDialog-auditBox").css("display", "block");
                let newnotAuditList = requestEnterDialog.initAuditList;
                let oldnotAuditList = requestEnterDialog.notAuditList;
                if (Array.isArray(newnotAuditList) && Array.isArray(oldnotAuditList)) {
                    let mergedList = [...newnotAuditList, ...oldnotAuditList];
                    // 用 Set 去重
                    let uniqueList = Array.from(new Map(mergedList.map(item => [item.id, item])).values());
                    requestEnterDialog.notAuditList = uniqueList;
                }
                let auditstate = requestEnterDialog.para.auditstate;
                var radios = document.getElementsByName("requestEnterDialog-isaudit");
                const auditBox = curModel.find(".requestEnterDialog-AuditInfo");
                auditBox.removeClass("waiting");
                auditBox.removeClass("nopass");
                auditBox.removeClass("pass");
                if (auditstate === '待审批') {
                    radios[0].checked = false;
                    radios[1].checked = false;
                    radios[0].value = 'f';
                    radios[1].value = 't';
                    auditBox.addClass("waiting");
                    curModel.find(".requestEnterDialog-auditinfo").prop("disabled", false);
                    curModel.find(".requestEnterDialog-isaudit").prop("disabled", false);
                    curModel.find(".requestEnterDialog-auditinfo").val("通过");
                    //禁用确定按钮
                    curModel.find(".requestEnterDialog-queding").css({
                        "cursor": "pointer"
                    }).prop("disabled", false);
                } else if (auditstate === '审批通过') {
                    radios[0].checked = false;
                    radios[1].checked = true;
                    radios[0].value = 'f';
                    radios[1].value = 't';
                    auditBox.addClass("pass");
                    curModel.find(".requestEnterDialog-auditinfo").prop("disabled", true);
                    curModel.find(".requestEnterDialog-isaudit").prop("disabled", true);
                    curModel.find(".requestEnterDialog-auditinfo").val(requestEnterDialog.para.auditinfo);
                    //禁用确定按钮
                    curModel.find(".requestEnterDialog-queding").css({
                        "cursor": "not-allowed"
                    }).prop("disabled", true);
                } else if (auditstate === '审批不通过') {
                    radios[0].checked = true;
                    radios[1].checked = false;
                    radios[0].value = 'f';
                    radios[1].value = 't';
                    auditBox.addClass("nopass");
                    curModel.find(".requestEnterDialog-auditinfo").prop("disabled", true);
                    curModel.find(".requestEnterDialog-isaudit").prop("disabled", true);
                    curModel.find(".requestEnterDialog-auditinfo").val(requestEnterDialog.para.auditinfo);
                    //禁用确定按钮
                    curModel.find(".requestEnterDialog-queding").css({
                        "cursor": "pointer"
                    }).prop("disabled", false);
                }
                if (requestEnterDialog.isTestManager !== "t") {
                    console.log("禁用")
                    //禁用是否通过,审批意见
                    if (auditstate === '待审批') {
                        curModel.find(".requestEnterDialog-auditinfo").val("");
                    }
                    curModel.find(".requestEnterDialog-auditinfo").prop("disabled", true);
                    curModel.find(".requestEnterDialog-isaudit").prop("disabled", true);
                    /*//禁用上一个按钮
                    curModel.find(".requestEnterDialog-lastbutton").css({
                        "background-color": "#ccc",
                        "color": "#999",
                        "cursor": "not-allowed"
                    }).prop("disabled", true);
                    //禁用下一个按钮
                    curModel.find(".requestEnterDialog-nextbutton").css({
                        "background-color": "#ccc",
                        "color": "#999",
                        "cursor": "not-allowed"
                    }).prop("disabled", true);*/
                }
                //ERP编号
                if (!(requestEnterDialog.para.erprequestno === '' || requestEnterDialog.para.erprequestno === null || requestEnterDialog.para.erprequestno === undefined)) {
                    $(".requestEnterDialog-erprequestno").val(requestEnterDialog.para.erprequestno);
                } else {
                    $(".requestEnterDialog-erprequestno").val("");
                }
                // 需求提出单位
                if (!(requestEnterDialog.para.submitdept === '' || requestEnterDialog.para.submitdept === null || requestEnterDialog.para.submitdept === undefined)) {
                    $(".requestEnterDialog-submitdept").val(requestEnterDialog.para.submitdept);
                } else {
                    $(".requestEnterDialog-submitdept").val("");
                }
                // 需求提出人
                if (!(requestEnterDialog.para.submituser === '' || requestEnterDialog.para.submituser === null || requestEnterDialog.para.submituser === undefined)) {
                    $(".requestEnterDialog-submituser").val(requestEnterDialog.para.submituser);
                } else {
                    $(".requestEnterDialog-submituser").val("");
                }
                // 开发负责人
                if (!(requestEnterDialog.para.devmanagernames === '' || requestEnterDialog.para.devmanagernames === null || requestEnterDialog.para.devmanagernames === undefined)) {
                    $(".requestEnterDialog-devmanagernames").val(requestEnterDialog.para.devmanagernames);
                } else {
                    $(".requestEnterDialog-devmanagernames").val("");
                }
                if (!(requestEnterDialog.para.devmanagercodes === '' || requestEnterDialog.para.devmanagercodes === null || requestEnterDialog.para.devmanagercodes === undefined)) {
                    $(".requestEnterDialog-devmanagercodes").val(requestEnterDialog.para.devmanagercodes);
                } else {
                    $(".requestEnterDialog-devmanagercodes").val("");
                }
                if (!(requestEnterDialog.para.requestno === '' || requestEnterDialog.para.requestno === null || requestEnterDialog.para.requestno === undefined)) {
                    curModel.find(".requestEnterDialog-requestno").val(requestEnterDialog.para.requestno);
                } else {
                    curModel.find(".requestEnterDialog-requestno").val("");
                }
                //要求完工日期
                if (requestEnterDialog.para.reqcompdate === '' || requestEnterDialog.para.reqcompdate === null || requestEnterDialog.para.reqcompdate === undefined) {
                    curModel.find(".requestEnterDialog-ulList").find(".requestEnterDialog-reqcompdate").val(GetDateStr(0));//GetDateStr(-1)
                } else {
                    $(".requestEnterDialog-reqcompdate").val(requestEnterDialog.para.reqcompdate);
                }
                //需求提出日期
                if (requestEnterDialog.para.reqdate === '' || requestEnterDialog.para.reqdate === null || requestEnterDialog.para.reqdate === undefined) {
                    curModel.find(".requestEnterDialog-ulList").find(".requestEnterDialog-reqdate").val("");//GetDateStr(-1)
                } else {
                    curModel.find(".requestEnterDialog-ulList").find(".requestEnterDialog-reqdate").val(requestEnterDialog.para.reqdate);
                }

                //需求概要
                if (requestEnterDialog.para.requesttitle === '' || requestEnterDialog.para.requesttitle === null || requestEnterDialog.para.requesttitle === undefined) {
                    $(".requestEnterDialog-requesttitle").val('');
                } else {
                    $(".requestEnterDialog-requesttitle").val(requestEnterDialog.para.requesttitle);
                }
                //需求详情
                if (requestEnterDialog.para.requestdetails === '' || requestEnterDialog.para.requestdetails === null || requestEnterDialog.para.requestdetails === undefined) {
                    $(".requestEnterDialog-requestdetails").val('');
                } else {
                    $(".requestEnterDialog-requestdetails").val(requestEnterDialog.para.requestdetails);
                }
                //在线文档
                if (requestEnterDialog.para.onlinedoc === '' || requestEnterDialog.para.onlinedoc === null || requestEnterDialog.para.onlinedoc === undefined) {
                    editor.txt.html('');
                } else {
                    editor.txt.html(requestEnterDialog.para.onlinedoc);
                }
                if (colselectArr.isdevuser === 't') {
                    if (requestEnterDialog.para.evaluateworktime === '' || requestEnterDialog.para.evaluateworktime === null || requestEnterDialog.para.evaluateworktime === undefined) {
                        $(".requestEnterDialog-evaluateworktime").val('');
                    } else {
                        $(".requestEnterDialog-evaluateworktime").val(requestEnterDialog.para.evaluateworktime);
                    }
                }
                var htm2 = '';//测试人员
                $.each(colselectArr.getSelectedTestUserList, function (ind, obj) {
                    htm2 += '<option value="' + obj.code + '">' + obj.value + '</option>';
                })
                $(".requestEnterDialog-testusercode").html(htm2);
                $.each(colselectArr.getSelectedTestUserList, function (ind, obj) {//优先级
                    if (requestEnterDialog.para.testusercode === '' || requestEnterDialog.para.testusercode === null || requestEnterDialog.para.testusercode === undefined) {
                        $(".requestEnterDialog-testusercode").val(colselectArr.getSelectedTestUserList[0].code);
                    } else if (requestEnterDialog.para.testusercode === obj.code) {
                        $(".requestEnterDialog-testusercode").val(obj.code);
                    }
                });
                var htm5 = '';//需求类型
                $.each(colselectArr.getRequestTypeList, function (ind, obj) {
                    htm5 += '<option value="' + obj.code + '">' + obj.value + '</option>';
                })
                $(".requestEnterDialog-requesttype").html(htm5);
                $.each(colselectArr.getRequestTypeList, function (ind, obj) {//优先级
                    if (requestEnterDialog.para.requesttype === '' || requestEnterDialog.para.requesttype === null || requestEnterDialog.para.requesttype === undefined) {
                        $(".requestEnterDialog-requesttype").val(colselectArr.getRequestTypeList[0].code);
                    } else if (requestEnterDialog.para.requesttype === obj.code) {
                        $(".requestEnterDialog-requesttype").val(obj.code);
                    }
                });

                var htm10 = '';//需求类型
                $.each(colselectArr.attributeList, function (ind, obj) {
                    htm10 += '<option value="' + obj.code + '">' + obj.value + '</option>';
                })
                $(".requestEnterDialog-attribute").html(htm10);
                $.each(colselectArr.attributeList, function (ind, obj) {//优先级
                    if (requestEnterDialog.para.attribute === '' || requestEnterDialog.para.attribute === null || requestEnterDialog.para.attribute === undefined) {
                        $(".requestEnterDialog-attribute").val(colselectArr.attributeList[0].code);
                    } else if (requestEnterDialog.para.attribute === obj.code) {
                        $(".requestEnterDialog-attribute").val(obj.code);
                    }
                });


                var htm8 = '';//UI人员
                $.each(colselectArr.uiuserlist, function (ind, obj) {
                    htm8 += '<option value="' + obj.code + '">' + obj.value + '</option>';
                })
                $(".requestEnterDialog-uiusercode").html(htm8);
                $.each(colselectArr.uiuserlist, function (ind, obj) {
                    if (requestEnterDialog.para.uiusercode === '' || requestEnterDialog.para.uiusercode === null
                        || requestEnterDialog.para.uiusercode === undefined) {
                        $(".requestEnterDialog-uiusercode").val(colselectArr.uiuserlist[0].code);
                    } else if (requestEnterDialog.para.uiusercode === obj.code) {
                        $(".requestEnterDialog-uiusercode").val(obj.code);
                    }
                });
            }
            var htm = '';//优先级
            $.each(colselectArr.getTaskLevelList, function (ind, obj) {
                htm += '<option value="' + obj.code + '">' + obj.value + '</option>';
            })
            $(".requestEnterDialog-level").html(htm);
            $.each(colselectArr.getTaskLevelList, function (ind, obj) {//优先级
                if (requestEnterDialog.para.level === '' || requestEnterDialog.para.level === null || requestEnterDialog.para.level === undefined) {
                    $(".requestEnterDialog-level").val(colselectArr.getTaskLevelList[0].code);
                } else if (requestEnterDialog.para.level === obj.code) {
                    $(".requestEnterDialog-level").val(obj.code);
                }
            });
            // 遍历所属项目列表,如果是修改,回显项目至输入框中
            $.each(colselectArr.itemList, function (ind, obj) {//所属项目
                if (requestEnterDialog.para.itemcode === ''
                    || requestEnterDialog.para.itemcode === null
                    || requestEnterDialog.para.itemcode === undefined) {
                    $(".requestEnterDialog-item").val(colselectArr.itemList[0].value);
                } else if (requestEnterDialog.para.itemcode === obj.code) {
                    $(".requestEnterDialog-item").val(obj.value);
                }
            })

            $(".requestEnterDialog-item").on("change", function () {
                requestEnterDialog.code = $(this).val();
            });

            //所属项目本地模糊搜索
            curModel.find(".requestEnterDialog-item").attr("autocomplete", "off");

            requestEnterDialog.initItem();

            //  遍历所属模块列表,如果是修改,回显模块至输入框中
            $.each(colselectArr.modelList, function (ind, obj) {//所属项目
                if (requestEnterDialog.para.modelcode === ''
                    || requestEnterDialog.para.modelcode === null
                    || requestEnterDialog.para.modelcode === undefined) {
                    $(".requestEnterDialog-modelcode").val(colselectArr.modelList[0].value);
                } else if (requestEnterDialog.para.modelcode === obj.code) {
                    $(".requestEnterDialog-modelcode").val(obj.value);
                }
            })

            $(".requestEnterDialog-modelcode").on("change", function () {
                requestEnterDialog.code = $(this).val();
            });

            //所属项目本地模糊搜索
            curModel.find(".requestEnterDialog-modelcode").attr("autocomplete", "off");

            requestEnterDialog.initModel();

            /**
             * 监听需求属性下拉列表,如果选择的是bug修复,隐藏UI人员下拉列表和预计UI工时输入框, 如果选择的是新需求,显示UI人员下拉列表
             */
            $(".requestEnterDialog-attribute").on("change", function () {
                if ($(this).val() === "bug") {
                    curModel.find('.uiusercode').css("display", "none");
                    // curModel.find('.uievaluateworktime').css("display", "none");
                    $(".requestEnterDialog-uiusercode").val((""));
                    // $(".requestEnterDialog-uievaluateworktime").val((""));
                } else if ($(this).val() === "new") {
                    curModel.find('.uiusercode').css("display", "block");
                    // curModel.find('.uievaluateworktime').css("display", "none");
                }
            });

            $(".requestEnterDialog-toolbar").searchtoolbarCreate(requestEnterDialog.searchtoolbar);
            $(".requestEnterDialog-Report").showdatagridCreate(headList, "requestEnterDialog");
            tbody = $(".requestEnterDialog-Report").find(".showdatagrid-tbody");

            function GetDateStr(AddDayCount) {
                var dd = new Date();
                dd.setDate(dd.getDate() + AddDayCount);//获取AddDayCount天后的日期
                var y = dd.getFullYear();
                var m = dd.getMonth() + 1;//获取当前月份的日期
                var d = dd.getDate();
                if (m < 10) {
                    m = "0" + m
                }
                if (d < 10) {
                    d = "0" + d
                }
                return y + "-" + m + "-" + d;
            }

            //如果需求状态不为录入中,审批不通过,禁用弹框的输入
            /*if ((requestEnterDialog.para.requeststate !== "S1" && requestEnterDialog.para.requeststate !== "S7" && requestEnterDialog.para.isTestManager !== "t")) {
                requestEnterDialog.disableInput();
            }*/
            if (requestEnterDialog.para.requeststate !== "S1" && requestEnterDialog.para.requeststate !== "S7" && requestEnterDialog.para.requeststate !== "S6" ) {
                requestEnterDialog.disableInput();
            }
            if (requestEnterDialog.para.id === '' || requestEnterDialog.para.id === null || requestEnterDialog.para.id === undefined) {
                requestEnterDialog.enableInput();
            }
            if (requestEnterDialog.isTestManager === "t") {
                // 上一个审批需求
                curModel.find(".requestEnterDialog-lastbutton").off("click").on("click", requestEnterDialog.lastAuditRequest);

                // 下一个审批需求
                curModel.find(".requestEnterDialog-nextbutton").off("click").on("click", requestEnterDialog.nextAuditRequest);
            } else {
                // 上一个审批需求
                curModel.find(".requestEnterDialog-lastbutton").off("click").on("click", requestEnterDialog.lastRequest);

                // 下一个审批需求
                curModel.find(".requestEnterDialog-nextbutton").off("click").on("click", requestEnterDialog.nextRequest);
            }
        }

        //禁用弹框中的输入功能
        requestEnterDialog.disableInput = function () {
            //禁用弹框中的输入框,下拉框,富文本输入框
            curModel.find("input,select,textarea").prop("disabled", true);
            if (requestEnterDialog.isTestManager === "t") {
                curModel.find(".requestEnterDialog-auditinfo").prop("disabled", false);
                curModel.find(".requestEnterDialog-isaudit").prop("disabled", false);
            }

            //禁用选择日期放大镜点击事件
            curModel.find(".requestEnterDialog-reqcompdatebox>i, .requestEnterDialog-reqcompdate").off("click", requestEnterDialog.showSelectDateDialog);
            curModel.find(".requestEnterDialogreqdatebox>i, .requestEnterDialog-reqdate").off("click", requestEnterDialog.showSelectReqDateDialog);
            curModel.find(".requestEnterDialog-devmanagerbox>i, .requestEnterDialog-devmanagernames").off("click", requestEnterDialog.showSelectDevManagerDialog);
            //隐藏弹框中中的确定按钮
            //禁用确定按钮点击事件
            // curModel.find(".requestEnterDialog-queding").off("click", requestEnterDialog.saveRequest);
            //禁用富文本输入框
            enterPreviewMode();
        }

        //打开弹框中的输入功能
        requestEnterDialog.enableInput = function () {
            //启用弹框中的输入框,下拉框,富文本输入框
            curModel.find("input,select,textarea").prop("disabled", false);
            curModel.find(".requestEnterDialog-devmanagernames").prop("disabled", true);
            //启用选择日期放大镜点击事件
            curModel.find(".requestEnterDialog-reqcompdatebox>i, .requestEnterDialog-reqcompdate").on("click", requestEnterDialog.showSelectDateDialog);
            curModel.find(".requestEnterDialogreqdatebox>i, .requestEnterDialog-reqdate").on("click", requestEnterDialog.showSelectReqDateDialog);
            curModel.find(".requestEnterDialog-devmanagerbox>i, .requestEnterDialog-devmanagernames").on("click", requestEnterDialog.showSelectDevManagerDialog);
            //启用
            // curModel.find(".requestEnterDialog-queding").on("click", requestEnterDialog.saveRequest);
            // curModel.find(".requestEnterDialog-button-div").css({display: "block"});
            //启用富文本输入框
            exitPreviewMode();
        }

        // 初始化所属项目下拉-支持本地模糊检索
        requestEnterDialog.initItem = function () {
            bindFuzzyqueryfunc.fuzzyqueryFunc(
                curModel.find(".requestEnterDialog-item"),
                curModel.find(".requestEnterDialog-item").closest("li"),
                colselectArr["itemList"]
            );
        }

        // 初始化所属项目下拉-支持本地模糊检索
        requestEnterDialog.initModel = function () {
            bindFuzzyqueryfunc.fuzzyqueryFunc(
                curModel.find(".requestEnterDialog-modelcode"),
                curModel.find(".requestEnterDialog-modelcode").closest("li"),
                colselectArr["modelList"]
            );
        }

        //获得辅助按钮需要加载哪里模块orderdatestart
        function getAssisModelInfo(backobj) {
            if (backobj.field === "reqcompdate") {//当页面有多个地方有辅助按钮是时需要根据返回信息来处理后在告诉辅助按钮载入哪个模块
                var backobj = {};
                backobj.data = {"addtime": "N", oWidth: "490px", oHeight: "450px", oLeft: "400px"};
                backobj.modelName = "calendarSelect";
                return backobj;
            }
        }

        //关闭新增/修改弹框
        requestEnterDialog.closeDialog = function () {
            // 移除键盘事件监听
            /*if (keydownHandler) {
                document.removeEventListener("keydown", keydownHandler);
                keydownHandler = null; // 清除引用
            }*/
            requestEnterDialog.requestid = "";
            requestEnterDialog.lastPageList = [];
            requestEnterDialog.notAuditList = [];
            requestEnterDialog.requestIdList = [];
            //启用弹框中的输入框,下拉框,富文本输入框
            requestEnterDialog.enableInput();
            var obj = {};
            obj.src = window.location.href + "";
            obj.resource = "requestEnter";
            obj.id = "normal";
            obj.modelName = "requestEnter";
            obj.methodName = "returnnew"
            obj.data = {};
            swModel.toMessage(obj);
            //删除已上传到文件服务器的文件,同时验证文件是否被引用
            var urlsArray = fileUrlJsonb.map(function (item) {
                return item.fileurl;
            });
            if (urlsArray.length > 0) {
                var formData = new FormData();
                formData.append("removefile", urlsArray);
                formData.append("id", requestEnterDialog.para.id);
                //是否显示正在加载数据
                if (swModel["platformmng"]) {
                    swModel["platformmng"].showloadimg("block");
                }
                $.ajax({
                    type: "post",
                    url: "/saas/func/requestEnter/removefile",
                    data: formData,
                    processData: false,
                    contentType: false,
                    success: function (data) {
                        //是否显示正在加载数据
                        if (swModel["platformmng"]) {
                            swModel["platformmng"].showloadimg("none");
                        }
                        if (data.STATUS === "OK") {
                            fileUrlJsonb = [];
                        } else {
                            mainModel.alertMessage(data.MSG);
                        }
                    },
                    error: function (data) {
                        //是否显示正在加载数据
                        if (swModel["platformmng"]) {
                            swModel["platformmng"].showloadimg("none");
                        }
                        mainModel.ajaxerror(data, curModel);
                    }
                })
            }
        }

        function returnnew1() {
            var obj = {};
            obj.src = window.location.href + "";
            obj.resource = "requestEnter";
            obj.id = "normal";
            obj.modelName = "requestEnter";
            obj.methodName = "returnnew1"
            obj.data = {};
            swModel.toMessage(obj);
        }

        // 展示选择要求完工日期弹框
        requestEnterDialog.showSelectDateDialog = function () {
            var Inpbefore = null;
            var prevOffset = $(this).prev().offset();
            if (prevOffset === undefined || prevOffset === null || prevOffset.length === '') {
                Inpbefore = $(this);
            } else {
                Inpbefore = $(this).prev();
            }
            var pTop = Inpbefore.offset().top + 30;
            var left = Inpbefore.offset().left;
            var arg = {};
            arg.getAssisModelInfo = function () {
                var backobj = {};
                backobj.modelName = "calendarSelect";
                backobj.data = {onlyone: "Y", oWidth: "485px", oHeight: "450px", oLeft: "400px"};
                return backobj;
            }
            mainModel.getAssisWindow("", arg, Inpbefore, pTop);
            const $popup = $(".platformmng-window-position");
            if ($popup.length > 0) {
                $popup.css("left", `${left}px`);
            }
        };

        // 展示选择需求提出日期弹框
        requestEnterDialog.showSelectReqDateDialog = function () {
            var Inpbefore = null;
            var prevOffset = $(this).prev().offset();
            if (prevOffset === undefined || prevOffset === null || prevOffset.length === '') {
                Inpbefore = $(this);
            } else {
                Inpbefore = $(this).prev();
            }
            var pTop = Inpbefore.offset().top + 30;
            var left = Inpbefore.offset().left;
            var arg = {};
            arg.getAssisModelInfo = function () {
                var backobj = {};
                backobj.modelName = "calendarSelect";
                backobj.data = {onlyone: "Y", oWidth: "485px", oHeight: "450px", oLeft: "400px"};
                return backobj;
            }
            mainModel.getAssisWindow("", arg, Inpbefore, pTop);
            const $popup = $(".platformmng-window-position");
            if ($popup.length > 0) {
                $popup.css("left", `${left}px`);
            }
        };

        //展示选择开发负责人弹框
        requestEnterDialog.showSelectDevManagerDialog = function () {
            var Inpbefore = null;
            var prevOffset = $(this).prev().offset();
            if (prevOffset === undefined || prevOffset === null || prevOffset.length === '') {
                Inpbefore = $(this);
            } else {
                Inpbefore = $(this).prev();
            }
            var pTop = Inpbefore.offset().top + 30;
            var left = Inpbefore.offset().left;
            var arg = {};
            var devmanagernames = curModel.find(".requestEnterDialog-devmanagernames").val();
            var devmanagercodes = curModel.find(".requestEnterDialog-devmanagercodes").val();
            arg.getAssisModelInfo = function () {
                var backobj = {};
                backobj.modelName = "selectDevManager";
                backobj.data = {
                    onlyone: "Y",
                    oWidth: "485px",
                    oHeight: "450px",
                    oLeft: "400px",
                    devmanagernames: devmanagernames,
                    devmanagercodes: devmanagercodes,
                };
                backobj.data.backstrfunc = function (data) {
                    curModel.find(".requestEnterDialog-devmanagernames").val(data.devmanagernames);
                    curModel.find(".requestEnterDialog-devmanagercodes").val(data.devmanagercodes);
                };
                return backobj;
            }
            mainModel.getAssisWindow("", arg, Inpbefore, pTop);
            const $popup = $(".platformmng-window-position");
            if ($popup.length > 0) {
                $popup.css("left", `${left}px`);
            }
        };

        requestEnterDialog.displaydata = function (data) {
            swModel.setPagePara(data.total, requestEnterDialog.para);//根据记录数计算总页数
            var html_td = '';
            $.each(data.DATA, function (ind, item) {
                html_td += '<tr>'
                $.each(headList, function (i, obj) {
                    if (obj.field === "unitflag") {
                        item[obj.field] = colselectArr[0][item[obj.field]];
                    }
                    var tdtext = item[obj.field];
                    if (!tdtext || tdtext === "null") {
                        tdtext = "";
                    }
                    var removeflag = obj.remove;
                    if (requestEnterDialog.oprationstatus === "add") {
                        removeflag = "";
                    }
                    var datatype = obj.datatype;
                    var disabled = "";
                    if (item["isreceiveflag"] === "t") {
                        datatype = "w"
                        disabled = "disabled = disabled";
                        removeflag = "";
                    }
                    if (obj.isCheckbox === "Y") {
                        if (tdtext === 't') {
                            tdtext = 'checked = checked'
                        } else {
                            tdtext = ''
                        }
                        html_td += '<td datatype="' + datatype + '"  field="' + obj.field + '" style="' + obj.style + '"><input type="checkbox" class="requestEnterDialog-childcheckbox" ' + tdtext + ' ' + disabled + ' name="' + obj.field + '" oldchecked="' + item[obj.field] + '"/></td>'
                    } else if (obj.isappendinput && obj.isappendinput === "true") {
                        html_td += '<td datatype="' + datatype + '"  field="' + obj.field + '" style="' + obj.style + '">' + removeflag + '<input type="hidden" name="' + obj.field + '" value="' + tdtext + '"/>' + '</td>'
                    } else {
                        html_td += '<td datatype="' + datatype + '"  field="' + obj.field + '" style="' + obj.style + '">' + tdtext + '</td>'
                    }
                })
                html_td += "</tr>";
            });
            tbody.html(html_td);
        }

        var preservationArr = [];
        var deleteArr = [];
        var filear = [];

        //文件上传验证
        var filenames = [];

        function validateAndProcessFiles(files) {
            if (files.length === 0) {
                if (swModel["platformmng"]) {
                    swModel["platformmng"].showloadimg("none");
                }
                return false;
            }


            $(".requestEnterDialogName").each(function () {
                filenames.push($(this).text().trim());
            });

            // 已上传文件数量
            let uploadFileNum = filenames.length;
            if (uploadFileNum === 3) {
                mainModel.alertMessage("最多上传三个文件!");
                return false;
            }

            // 检查新上传文件是否有重复文件名
            for (var i = 0; i < files.length; i++) {
                if (filenames.indexOf(files[i].name) !== -1) {
                    mainModel.alertMessage("文件名重复，请重新命名上传文件");
                    return false;
                }
            }

            var totalSize = 0;
            for (var i = 0; i < files.length; i++) {
                totalSize += files[i].size;
            }

            var totalSizeInMb = totalSize / (1024 * 1024);
            if (totalSizeInMb >= 20) {
                mainModel.alertMessage("文件大小不能超过20Mb");
                return false;
            }
            return true;
        }

        //上传文件
        curModel.find(".requestEnterDialog-UploadFiles").off("change").on("change", function () {
            filenames = [];
            var _this = $(this);
            if (swModel["platformmng"]) {
                swModel["platformmng"].showloadimg("block");
            }
            var files = _this.prop('files');

            let processFiles = validateAndProcessFiles(files);
            if (processFiles) {
                swModel.savefilebackfunc(files[0], "requestEnter", "doa:", requestEnterDialog.uploadFile, "", "");
            } else {
                if (swModel["platformmng"]) {
                    swModel["platformmng"].showloadimg("none");
                }
                curModel.find(".requestEnterDialog-UploadFiles").val("");
            }
        });

        var fileUrlJsonb = [];
        // 单个上传回调
        requestEnterDialog.uploadFile = function (obj) {
            if (swModel["platformmng"]) {
                swModel["platformmng"].showloadimg("block");
            }
            var formData = new FormData();
            formData.append("uuid", obj.getuuid);
            formData.append("fileName", obj.filename);
            $.ajax({
                type: "post",
                url: "/saas/func/requestEnter/uploadFile",
                data: formData,
                processData: false,
                contentType: false,
                success: function (data) {
                    if (swModel["platformmng"]) {
                        swModel["platformmng"].showloadimg("none");
                    }
                    if (data.STATUS === "OK") {
                        var currentCount = $(".requestEnterDialogListBox").find("li").length;
                        fileData = data.DATA;
                        fileUrlJsonb.push(fileData);
                        if (requestEnterDialog.para.id === '' || requestEnterDialog.para.id === null || requestEnterDialog.para.id === undefined) {
                            preservationArr.push(fileData);
                        } else {
                            attachments.push(fileData);
                        }
                        var ind = currentCount++;
                        //截取fileData.filename前五位,后面拼...
                        let filename = fileData.filename.substring(0, 5) + "...";
                        var newFileHtml = '<li>' +
                            '<span class="requestEnterDialogName">' + filename + '</span>' +
                            '<button class="requestEnterDialogDelete" value="' + ind + '" fileurl="' + fileData.fileurl + '">删除</button>' +
                            '</li>';
                        $(".requestEnterDialogListBox").append(newFileHtml);
                    } else {
                        mainModel.alertMessage(data.MSG);
                    }

                },
                error: function (data) {
                    if (swModel["platformmng"]) {
                        swModel["platformmng"].showloadimg("none");
                    }
                    mainModel.ajaxerror(data, curModel);
                }
            });
        }

        //删除附件
        $(".requestEnterDialogListBox").on("click", ".requestEnterDialogDelete", function () {
            var fname = '';
            if (requestEnterDialog.para.id === '' || requestEnterDialog.para.id === null || requestEnterDialog.para.id === undefined) {
                deleteArr.push(preservationArr[$(this).val()].fileurl);
                preservationArr.splice($(this).val(), 1);
                filear.splice($(this).val(), 1);
                var fileurl = $(this).attr("fileurl");

                var html = '';
                $.each(preservationArr, function (ind, obj) {
                    let filename = obj.filename.substring(0, 5) + "...";
                    html += '<li>'
                    html += '<span class="requestEnterDialogName">' + filename + '</span>'
                    html += '<button class="requestEnterDialogDelete" value="' + ind + '" fileurl="' + obj.fileurl + '">删除</button>'
                    html += '</li>'
                })
                html += '上传文件不得大于20Mb';
                $(".requestEnterDialogListBox").html(html);
            } else {
                if (attachments[$(this).val()].fileurl === '' || attachments[$(this).val()].fileurl === null || attachments[$(this).val()].fileurl === undefined) {
                    fname = attachments[$(this).val()].filename;
                    for (var i = 0; i < filear.length; i++) {
                        if (filear[i][0].name === fname) {
                            filear.splice(i, 1)
                        }
                    }
                } else {
                    deleteArr.push(attachments[$(this).val()].fileurl)
                }
                attachments.splice($(this).val(), 1);
                var fileurl = $(this).attr("fileurl");
                var html = '';
                $.each(attachments, function (ind, obj) {
                    let isuploaduser = obj.isuploaduser;
                    let filename = obj.filename.substring(0, 5) + "...";
                    html += '<li>';
                    html += '<span class="requestEnterDialogName">' + filename + '</span>';

                    // isuploaduser为'f'时按钮禁用
                    if (isuploaduser === 'f') {
                        html += '<button class="requestEnterDialogDelete disabled" value="' + ind + '" fileurl="' + obj.fileurl + '" disabled>删除</button>';
                    } else {
                        html += '<button class="requestEnterDialogDelete" value="' + ind + '" fileurl="' + obj.fileurl + '">删除</button>';
                    }

                    html += '</li>';
                });
                html += '上传文件不得大于20Mb';
                $(".requestEnterDialogListBox").html(html);
            }

        })

        requestEnterDialog.saveGeplace = function (obj) {
            curModel.find(".requestEnterDialog-queding button").click();
        }

        // 验证表单数据是否合法
        function validateFormData() {
            //要求完工日期
            var reqcompdate = curModel.find(".requestEnterDialog-reqcompdate").val();
            //需求提出日期
            var reqdate = curModel.find(".requestEnterDialog-reqdate").val();
            var requesttype = curModel.find(".requestEnterDialog-requesttype").val();
            var attribute = curModel.find(".requestEnterDialog-attribute").val();
            var devmanagernames = curModel.find(".requestEnterDialog-devmanagernames").val();
            var requesttitle = curModel.find(".requestEnterDialog-requesttitle").val();
            var requestdetails = curModel.find(".requestEnterDialog-requestdetails").val();
            var itemname = curModel.find(".requestEnterDialog-item").val();
            // 所属模块,需求提出单位,需求提出人
            let modelname = curModel.find(".requestEnterDialog-modelcode").val();
            let ubmitdept = curModel.find(".requestEnterDialog-submitdept").val();
            let submituser = curModel.find(".requestEnterDialog-submituser").val();
            //测试人员
            var testusercode = curModel.find(".requestEnterDialog-testusercode").val();
            let evaluateworktime = curModel.find(".requestEnterDialog-evaluateworktime").val();
            // 所属项目
            if (itemname === "") {
                mainModel.alertMessage("请选择所属项目!", function () {
                    curModel.find(".requestEnterDialog-item").focus();
                });
                return false;
            }
            // 所属模块
            if (modelname === "") {
                mainModel.alertMessage("请选择所属模块!", function () {
                    curModel.find(".requestEnterDialog-modelcode").focus();
                });
                return false;
            }

            //需求概要
            if (requesttitle === "") {
                mainModel.alertMessage("请输入需求概要!", function () {
                    curModel.find(".requestEnterDialog-requesttitle").focus();
                });
                return false;
            }

            //需求类型
            if (requesttype === "") {
                mainModel.alertMessage("请选择需求类型!", function () {
                    curModel.find(".requestEnterDialog-requesttype").focus();
                });
                return false;
            }

            // 需求提出日期
            if (reqdate === "") {
                mainModel.alertMessage("请填写需求提出日期!", function () {
                    curModel.find(".requestEnterDialog-reqdate").focus();
                });
                return false;
            }
            if (!checkdata(reqdate, "v_date", "")) {
                mainModel.alertMessage("需求提出日期输入的日期格式不正确 格式:yyyy-mm-dd", function () {
                    curModel.find(".requestEnterDialog-reqdate").focus();
                });
                return false;
            }

            // 要求完工日期
            if (reqcompdate === "") {
                mainModel.alertMessage("请填写要求要完工日期!", function () {
                    curModel.find(".requestEnterDialog-reqcompdate").focus();
                });
                return false;
            }
            if (!checkdata(reqcompdate, "v_date", "")) {
                mainModel.alertMessage("要完工日期输入的日期格式不正确 格式:yyyy-mm-dd", function () {
                    curModel.find(".requestEnterDialog-reqcompdate").focus();
                });
                return false;
            }

            //检验需求提出日期不能比要求完工日期大
            if (reqdate > reqcompdate) {
                mainModel.alertMessage("需求提出日期不能大于要求完工日期!", function () {
                    curModel.find(".requestEnterDialog-reqdate").focus();
                });
                return false;
            }

            //需求属性
            if (attribute === "") {
                mainModel.alertMessage("请选择需求属性!", function () {
                    curModel.find(".requestEnterDialog-attribute").focus();
                });
                return false;
            }

            // 需求提出单位
            if (ubmitdept === "") {
                mainModel.alertMessage("请填写需求提出单位!", function () {
                    curModel.find(".requestEnterDialog-ubmitdept").focus();
                });
                return false;
            }

            // 需求提出人
            if (submituser === "") {
                mainModel.alertMessage("请填写需求提出人!", function () {
                    curModel.find(".requestEnterDialog-submituser").focus();
                });
                return false;
            }

            //开发负责人
            if (devmanagernames === "") {
                mainModel.alertMessage("请选择开发负责人!", function () {
                    curModel.find(".requestEnterDialog-devmanagernames").focus();
                });
                return false;
            }

            // 测试人员
            if (testusercode === "") {
                mainModel.alertMessage("请选择测试人员!", function () {
                    curModel.find(".requestEnterDialog-testusercode").focus();
                });
                return false;
            }

            //当选择了UI人员时,预计UI工时为必填
            var pattern = /^([0]|[1-9]\d*)(\.\d{1,1})?$/;
            // 预计工时
            if (colselectArr.isdevuser === 't') {
                if (evaluateworktime === "") {
                    mainModel.alertMessage("请填写预计工时!", function () {
                        curModel.find(".requestEnterDialog-evaluateworktime").focus();
                    });
                    return false;
                } else {
                    if (!pattern.test(evaluateworktime)) {
                        mainModel.alertMessage("预计工时请输入大于等于零的整数或最多一位小数！", function () {
                            curModel.find(".requestEnterDialog-evaluateworktime").focus();
                        });
                        return false;
                    }
                }
            }

            //需求概要
            if (requestdetails === "") {
                mainModel.alertMessage("请输入需求详情!", function () {
                    curModel.find(".requestEnterDialog-requestdetails").focus();
                });
                return false;
            }

            return true;
        }

        // 保存需求
        requestEnterDialog.saveRequest = function (obj) {
            if (!validateFormData()) {
                return false;
            }
            var level = curModel.find(".requestEnterDialog-level").val();
            var reqcompdate = curModel.find(".requestEnterDialog-reqcompdate").val();
            var reqdate = curModel.find(".requestEnterDialog-reqdate").val();
            let itemcode = curModel.find("input[name=item]").val();
            $.each(colselectArr["itemList"], function (index, item) {
                itemcode === item.value && (itemcode = item.code);
            })
            let itemname = curModel.find("input[name=item]").val();
            var requesttype = curModel.find(".requestEnterDialog-requesttype").val();
            var attribute = curModel.find(".requestEnterDialog-attribute").val();
            var erprequestno = curModel.find(".requestEnterDialog-erprequestno").val();

            // 所属模块
            let modelcode = curModel.find("input[name=modelcode]").val();
            $.each(colselectArr["modelList"], function (index, item) {
                modelcode === item.value && (modelcode = item.code);
            })
            let modelname = curModel.find("input[name=modelcode]").val();

            // 需求提出单位,需求提出人
            var submitdept = curModel.find(".requestEnterDialog-submitdept").val();
            var submituser = curModel.find(".requestEnterDialog-submituser").val();

            var requesttitle = curModel.find(".requestEnterDialog-requesttitle").val();
            var requestdetails = curModel.find(".requestEnterDialog-requestdetails").val();
            var testusercode = curModel.find(".requestEnterDialog-testusercode").val();
            var devmanagernames = curModel.find(".requestEnterDialog-devmanagernames").val();
            var devmanagercodes = curModel.find(".requestEnterDialog-devmanagercodes").val();
            var requestno = curModel.find(".requestEnterDialog-requestno").val();
            var uiusercode = curModel.find(".requestEnterDialog-uiusercode").val();
            // var uievaluateworktime = curModel.find(".requestEnterDialog-uievaluateworktime").val();
            var evaluateworktime = curModel.find(".requestEnterDialog-evaluateworktime").val();
            var text = editor.txt.html().replace(/<\/?((?!img).)*?\/?>/g, "").replace(/&nbsp;/ig, "");
            var html1 = '';
            if (text.trim() !== "") {
                html1 = editor.txt.html();
            }
            // 验证 html1 的大小
            var blob = new Blob([html1], { type: 'text/html' });
            if (blob.size > 1048576) { // 1MB = 1048576 bytes
                mainModel.alertMessage("在线文档内容限制在1兆以内！");
                return false;
            }

            var formData = new FormData();
            for (var i = 0; i < filear.length; i++) {
                for (var j = 0; j < filear[i].length; j++) {
                    formData.append("upfiles", filear[i][j]);
                }
            }
            formData.append("level", level);
            formData.append("reqcompdate", reqcompdate);
            formData.append("reqdate", reqdate);
            formData.append("itemcode", itemcode);
            formData.append("itemname", itemname);
            formData.append("requesttype", requesttype);
            formData.append("attribute", attribute);
            formData.append("erprequestno", erprequestno);

            // 所属模块,需求提出单位,需求提出人
            formData.append("modelcode", modelcode);
            formData.append("modelname", modelname);
            formData.append("submitdept", submitdept);
            formData.append("submituser", submituser);

            formData.append("requesttitle", requesttitle);
            formData.append("requestdetails", requestdetails);
            formData.append("testusercode", testusercode);
            formData.append("devmanagercodes", devmanagercodes);
            formData.append("devmanagernames", devmanagernames);
            if (uiusercode !== "" && uiusercode !== null && uiusercode !== undefined) {
                formData.append("uiusercode", uiusercode);
            }
            if (requestno !== "" && requestno !== null && requestno !== undefined) {
                formData.append("requestno", requestno);
            }
            if (colselectArr.isdevuser === 't') {
                formData.append("evaluateworktime", evaluateworktime);
            }
            formData.append("onlinedoc", html1);
            var deleteArrSet = new Set(deleteArr);
            deleteArr = Array.from(deleteArrSet);
            formData.append("urls", deleteArr);

            if (requestEnterDialog.para.id) {
                formData.append("id", requestEnterDialog.para.id);
            }

            if (obj.getuuid && obj.filename) {
                formData.append("uuid", obj.getuuid);
                formData.append("fileName", obj.filename);
            }
            //是否显示正在加载数据
            if (swModel["platformmng"]) {
                swModel["platformmng"].showloadimg("block");
            }
            $.ajax({
                type: "post",
                url: "/saas/func/requestEnter/saveorupdate",
                data: formData,
                processData: false,
                contentType: false,
                success: function (data) {
                    //是否显示正在加载数据
                    if (swModel["platformmng"]) {
                        swModel["platformmng"].showloadimg("none");
                    }
                    if (data.STATUS === "OK") {
                        /*mainModel.alertMessage("处理成功", function () {
                            if (requestEnterDialog.isTestManager !== "t") {
                                returnnew1();
                            } else {
                                requestEnterDialog.searchById(data.DATA);
                            }
                        });*/
                        mainModel.alertMessage(data.DATA, function () {
                            returnnew1();
                        });
                    } else {
                        mainModel.alertMessage(data.MSG);
                    }
                },
                error: function (data) {
                    //是否显示正在加载数据
                    if (swModel["platformmng"]) {
                        swModel["platformmng"].showloadimg("none");
                    }
                    mainModel.ajaxerror(data, curModel);
                }
            });
        };

        //保存或修改数据
        curModel.find(".requestEnterDialog-queding").on("click", requestEnterDialog.saveRequest);

        //关闭弹框
        curModel.find(".requestEnterDialog-close").on("click", requestEnterDialog.closeDialog);
        curModel.find(".requestEnterDialog-quxiao").on("click", requestEnterDialog.closeDialog);

        document.getElementById('requestEnterDialog-isauditboxID').addEventListener('click', function (event) {
            let target = event.target;

            // 获取 radio 选项
            let radioInputs = document.querySelectorAll('.requestEnterDialog-isaudit');

            // 如果 radio 被禁用，则阻止点击事件
            if ([...radioInputs].some(input => input.disabled)) {
                event.stopPropagation();
                event.preventDefault();
                return;
            }
            if (requestEnterDialog.isTestManager !== "t") {
                mainModel.alertMessage("您不是测试经理，不可审批需求！");
                return;
            }

            let radio = null;

            // 兼容点击 <span>，让它触发相应的 radio 选中
            if (target.tagName === "SPAN") {
                radio = target.previousElementSibling;

                // 获取 <span> 的文本内容，去掉首尾空格
                let spanText = target.textContent.trim();
                if (spanText === "是否通过*：") {
                    return;
                }

                // 只有当 <span> 内容为 "通过" 或 "不通过" 时才触发 radio 选中
                if ((spanText === "通过" || spanText === "不通过") && radio && radio.type === "radio" && !radio.disabled) {
                    radio.checked = true;
                    // ✅ 手动触发 `change` 事件，避免 `click` 事件的二次触发问题
                    radio.dispatchEvent(new Event("change", { bubbles: true }));
                    return;
                }
            } else if (target.tagName === "INPUT" && target.type === "radio") {
                radio = target; // 直接点击 radio
            } else {
                return; // 其他情况不处理
            }

            // ✅ **仅在 `radio` 变化时执行逻辑**
            let isaudit = document.querySelector('input[name="requestEnterDialog-isaudit"]:checked')?.value;

            let auditinfo = curModel.find(".requestEnterDialog-auditinfo").val();
            var radios = document.getElementsByName("requestEnterDialog-isaudit");

            if (auditinfo === "") {
                mainModel.alertMessage("审批意见不能为空！");
                radios[0].checked = false;
                radios[1].checked = false;
                radios[0].value = 'f';
                radios[1].value = 't';
                curModel.find(".requestEnterDialog-AuditInfo").removeClass("pass nopass").addClass("waiting");
                return;
            }
            if (isaudit === 't') {
                curModel.find(".requestEnterDialog-AuditInfo").removeClass("pass nopass waiting").addClass("pass");
            } else {
                curModel.find(".requestEnterDialog-AuditInfo").removeClass("pass nopass waiting").addClass("nopass");
                if (auditinfo === "通过") {
                    mainModel.alertMessage("审批意见不能为空！！");
                    radios[0].checked = false;
                    radios[1].checked = false;
                    radios[0].value = 'f';
                    radios[1].value = 't';
                    curModel.find(".requestEnterDialog-auditinfo").val("");
                    curModel.find(".requestEnterDialog-AuditInfo").removeClass("nopass").addClass("waiting");
                    return;
                }
            }

            let data = requestEnterDialog.isChecked();
            if (data) {
                requestEnterDialog.auditRequest(data);
            } else {
                radios[0].checked = false;
                radios[1].checked = false;
                radios[0].value = 'f';
                radios[1].value = 't';
            }
        });

        /*curModel.find(".requestEnterDialog-auditinfo").off("click").on("click", function () {
            let auditinfo = curModel.find(".requestEnterDialog-auditinfo").val();
            if (requestEnterDialog.isTestManager === "t") {
                if (auditinfo === "") {
                    curModel.find(".requestEnterDialog-auditinfo").val("通过");
                }
            }
        });*/

        //校验是否通过
        requestEnterDialog.isChecked = function () {
            let auditinfo = curModel.find(".requestEnterDialog-auditinfo").val();
            let isaudit = "t";
            let ssex = document.getElementsByName("requestEnterDialog-isaudit");

            if (!ssex[0].checked && !ssex[1].checked) {
                mainModel.alertMessage("请选择是否通过！");
                return false;  // 校验失败返回 false
            }

            isaudit = ssex[0].checked ? ssex[0].value : ssex[1].value;

            if (!auditinfo || auditinfo.trim() === "") {
                mainModel.alertMessage("审批意见不能为空");
                return false;
            }

            if (auditinfo.length > 200) {
                mainModel.alertMessage("审批意见超出字符长度限制");
                return false;
            }
            //pass: 审批通过，nopass: 审批不通过, rollback: 反审批
            isaudit = isaudit === "t" ? "pass" : "nopass";
            return {
                requestno: requestEnterDialog.para.requestno,
                isaudit: isaudit,
                auditinfo: auditinfo,
            };
        };

        //requestEnterDialog-audit
        requestEnterDialog.auditRequest = function (data) {
            let requestid = requestEnterDialog.para.id;
            if (data) {
                //是否显示正在加载数据
                if (swModel["platformmng"]) {
                    swModel["platformmng"].showloadimg("block");
                }
                $.ajax({
                    type: "post",
                    url: "/saas/func/requestEnter/auditRequest",
                    data: data,
                    success: function (data) {
                        //是否显示正在加载数据
                        if (swModel["platformmng"]) {
                            swModel["platformmng"].showloadimg("none");
                        }
                        if (data.STATUS === "OK") {
                            requestEnterDialog.searchById(requestid);
                        } else {
                            mainModel.alertMessage(data.MSG);
                        }
                    },
                    error: function (data) {
                        //是否显示正在加载数据
                        if (swModel["platformmng"]) {
                            swModel["platformmng"].showloadimg("none");
                        }
                        mainModel.ajaxerror(data, curModel);
                    }
                })
            }
        };

        // “下一个审批需求” 按钮逻辑
        requestEnterDialog.nextAuditRequest = function () {
            requestEnterDialog.getNotAuditList().then(() => {
                let notAuditList = requestEnterDialog.notAuditList; // 所有未审核的需求
                let lastPageList = requestEnterDialog.lastPageList; // 已访问的需求
                let requestid = requestEnterDialog.requestid || requestEnterDialog.para.id;

                requestid = Number(requestid);
                console.log("当前 ID：" + requestid);

                // 如果当前 ID 还没存入 lastPageList，则加入
                if (!lastPageList.some(item => item.id === requestid)) {
                    lastPageList.push({ id: requestid });
                }

                let currentIndex = lastPageList.findIndex(item => item.id === requestid);
                let nextIndex = currentIndex + 1;

                if (nextIndex < lastPageList.length) {
                    // 访问 lastPageList 里的下一个 ID
                    let nextId = lastPageList[nextIndex].id;
                    requestEnterDialog.requestid = nextId;
                    curModel.find(".requestEnterDialog-lastbutton").css({
                        "background-color": "#f0f0f0",
                        "color": "#24341e",
                        "cursor": "pointer"
                    }).prop("disabled", false);
                    requestEnterDialog.searchById(nextId);
                } else {
                    // **找出 notAuditList 里还未访问的 ID**
                    let notVisited = notAuditList.filter(item =>
                        !lastPageList.some(lastItem => lastItem.id === item.id)
                    );

                    if (notVisited.length > 0) {
                        // 访问未访问的第一个需求
                        let nextId = notVisited[0].id;
                        requestEnterDialog.requestid = nextId;
                        lastPageList.push({ id: nextId }); // 记录访问
                        curModel.find(".requestEnterDialog-lastbutton").css({
                            "background-color": "#f0f0f0",
                            "color": "#24341e",
                            "cursor": "pointer"
                        }).prop("disabled", false);
                        requestEnterDialog.searchById(nextId);
                    } else {
                        // **所有需求都已访问完，禁用“下一个”按钮**
                        curModel.find(".requestEnterDialog-nextbutton").css({
                            "background-color": "#ccc",
                            "color": "#999",
                            "cursor": "not-allowed"
                        }).prop("disabled", true);
                        console.log("已经是最后一个需求，无法继续");
                        mainModel.alertMessage("都审核完啦，待会再来吧！");
                    }
                }

                console.log("Next Request ID:", requestEnterDialog.requestid);
                console.log("Last Page List:", lastPageList);
            });
        };

        // “上一个审批需求” 按钮逻辑
        requestEnterDialog.lastAuditRequest = function () {
            let lastPageList = requestEnterDialog.lastPageList;
            let requestid = requestEnterDialog.requestid || requestEnterDialog.para.id;

            requestid = Number(requestid);
            console.log("当前 ID：" + requestid);

            let currentIndex = lastPageList.findIndex(item => item.id === requestid);
            if (currentIndex === -1) {
                console.error("当前 ID 未找到");
                return;
            }

            let prevIndex = currentIndex - 1;
            if (prevIndex >= 0) {
                // 访问 lastPageList 里的上一个 ID
                let prevId = lastPageList[prevIndex].id;
                requestEnterDialog.requestid = prevId;
                curModel.find(".requestEnterDialog-nextbutton").css({
                    "background-color": "#f0f0f0",
                    "color": "#24341e",
                    "cursor": "pointer"
                }).prop("disabled", false);
                requestEnterDialog.searchById(prevId);
            } else {
                // **已经是第一个，禁用“上一个”按钮**
                curModel.find(".requestEnterDialog-lastbutton").css({
                    "background-color": "#ccc",
                    "color": "#999",
                    "cursor": "not-allowed"
                }).prop("disabled", true);
                console.log("已经是第一个需求，无法再往前");
                mainModel.alertMessage("已经是第一个了");
            }

            console.log("Previous Request ID:", requestEnterDialog.requestid);
        };

        //"上一个需求"按钮逻辑
        requestEnterDialog.lastRequest = function () {
            let requestIdList = requestEnterDialog.requestIdList;
            console.log("下一个需求")
            console.log(requestIdList);
            console.log("下一个需求")
            let requestid = requestEnterDialog.para.id;
            if (requestid === undefined) {
                requestid = requestEnterDialog.requestid;
            }

            if (!requestIdList || requestIdList.length === 0) {
                return;
            }

            let index = requestIdList.indexOf(requestid);
            // 先恢复“下一个”按钮的样式
            curModel.find(".requestEnterDialog-nextbutton").css({
                "background-color": "#f0f0f0",
                "color": "#24341e",
                "cursor": "pointer"
            }).prop("disabled", false);

            if (index === -1 || index === 0) {
                mainModel.alertMessage("已经是第一个了");
                curModel.find(".requestEnterDialog-lastbutton").css({
                    "background-color": "#ccc",
                    "color": "#999",
                    "cursor": "not-allowed"
                }).prop("disabled", true);
            } else {
                let prevId = requestIdList[index - 1];
                requestEnterDialog.requestid = prevId;
                requestEnterDialog.searchById(prevId);
            }
        };

        //"下一个需求"按钮逻辑
        requestEnterDialog.nextRequest = function () {
            let requestIdList = requestEnterDialog.requestIdList;
            console.log("上一个需求")
            console.log(requestIdList);
            console.log("上一个需求")
            let requestid = requestEnterDialog.para.id
            if (requestid === undefined) {
                requestid = requestEnterDialog.requestid;
            }

            if (!requestIdList || requestIdList.length === 0) {
                return;
            }

            let index = requestIdList.indexOf(requestid);

            // 先恢复“上一个”按钮的样式
            curModel.find(".requestEnterDialog-lastbutton").css({
                "background-color": "#f0f0f0",
                "color": "#24341e",
                "cursor": "pointer"
            }).prop("disabled", false);

            if (index === -1 || index >= requestIdList.length - 1) {
                mainModel.alertMessage("已经是最后了");
                curModel.find(".requestEnterDialog-nextbutton").css({
                    "background-color": "#ccc",
                    "color": "#999",
                    "cursor": "not-allowed"
                }).prop("disabled", true);
            } else {
                let nextId = requestIdList[index + 1];
                requestEnterDialog.requestid = nextId;
                requestEnterDialog.searchById(nextId);
            }
        };

        //获取未审核需求id列表
        requestEnterDialog.getNotAuditList = function () {
            return new Promise((resolve, reject) => { // 返回 Promise
                // 是否显示正在加载数据
                if (swModel["platformmng"]) {
                    swModel["platformmng"].showloadimg("block");
                }

                $.ajax({
                    type: "post",
                    url: "/saas/func/requestEnter/getNotAuditList",
                    success: function (data) {
                        // 是否显示正在加载数据
                        if (swModel["platformmng"]) {
                            swModel["platformmng"].showloadimg("none");
                        }

                        if (data.STATUS === "OK") {
                            let oldnotAuditList = requestEnterDialog.notAuditList;
                            let newnotAuditList = data.DATA;

                            if (Array.isArray(newnotAuditList) && Array.isArray(oldnotAuditList)) {
                                let mergedList = [...newnotAuditList, ...oldnotAuditList];
                                let uniqueList = Array.from(new Map(mergedList.map(item => [item.id, item])).values());
                                requestEnterDialog.notAuditList = uniqueList;
                            }

                            resolve(); // 成功后调用 resolve()
                        } else {
                            mainModel.alertMessage(data.MSG);
                            reject(new Error(data.MSG)); // 失败时调用 reject()
                        }
                    },
                    error: function (data) {
                        mainModel.ajaxerror(data, curModel);

                        if (swModel["platformmng"]) {
                            swModel["platformmng"].showloadimg("none");
                        }

                        reject(new Error("请求失败"));
                    }
                });
            });
        };



        /**
         * 根据id查询需求明细
         * @param id 需求id
         */
        requestEnterDialog.searchById = function (id) {
            //是否显示正在加载数据
            if (swModel["platformmng"]) {
                swModel["platformmng"].showloadimg("block");
            }
            //清空requestEnterDialog.para中的数据
            requestEnterDialog.para = {};
            $.ajax({
                type: "post",
                url: "/saas/func/requestEnter/searchById",
                data: {
                    id: id
                },
                success: function (data) {
                    //是否显示正在加载数据
                    if (swModel["platformmng"]) {
                        swModel["platformmng"].showloadimg("none");
                    }
                    if (data.STATUS === "OK") {
                        let model = data.DATA.model;
                        let notAuditList = data.DATA.notAuditList;
                        curModel.find(".requestEnterDialog-div").attr("modelalias", "requestEnterDialog" + (Math.round(Math.random() * 1000)));
                        let testusercode = "";
                        let requestno = "";
                        let erprequestno = "";
                        let requestdetails = "";
                        let requesttype = "";
                        let attribute = "";
                        let onlinedoc = "";
                        let devmanagernames = "";
                        let devmanagercodes = "";
                        let uiusercode = "";
                        let uievaluateworktime = "";
                        let evaluateworktime = "";
                        let submitdept = "";
                        let submituser = "";
                        let modelcode = "";
                        let reqdate = "";
                        let auditinfo = "";
                        let auditstate = "";
                        if (model.testusercode) {
                            testusercode = model.testusercode;
                        }
                        if (model.requestno) {
                            requestno = model.requestno;
                        }
                        if (model.erprequestno) {
                            erprequestno = model.erprequestno;
                        }
                        if (model.requestdetails) {
                            requestdetails = model.requestdetails;
                        }
                        if (model.requesttype) {
                            requesttype = model.requesttype;
                        }
                        if (model.onlinedoc) {
                            onlinedoc = model.onlinedoc;
                        }
                        if (model.devmanagercodes) {
                            devmanagercodes = model.devmanagercodes;
                        }
                        if (model.devmanagernames) {
                            devmanagernames = model.devmanagernames;
                        }
                        if (model.uiusercode) {
                            uiusercode = model.uiusercode;
                        }
                        if (model.uievaluateworktime) {
                            uievaluateworktime = model.uievaluateworktime;
                        }
                        if (model.evaluateworktime) {
                            evaluateworktime = model.evaluateworktime;
                        }
                        if (model.submitdept) {
                            submitdept = model.submitdept;
                        }
                        if (model.submituser) {
                            submituser = model.submituser;
                        }
                        if (model.modelcode) {
                            modelcode = model.modelcode;
                        }
                        if (model.reqdate) {
                            reqdate = model.reqdate;
                        }
                        if (model.attribute) {
                            attribute = model.attribute;
                        }
                        if (model.auditinfo) {
                            auditinfo = model.auditinfo;
                        }
                        if (model.auditstate) {
                            auditstate = model.auditstate;
                        }
                        requestEnterDialog.para = {
                            "modelalias": curModel.find(".requestEnterDialog-div").attr("modelalias"),
                            "id": model.id,
                            "itemcode": model.itemcode,
                            "level": model.level,
                            "reqcompdate": model.reqcompdate,
                            "reqdate": reqdate,
                            "requesttitle": model.requesttitle,
                            //需求状态: S1 录入中,S2 新需求,S3 处理中,S4 已完成,S5 终止
                            "requeststate": model.requeststate,
                            "requestno": requestno,
                            "erprequestno": erprequestno,
                            "requestdetails": requestdetails,
                            "requesttype": requesttype,
                            "attribute": attribute,
                            "testusercode": testusercode,
                            "onlinedoc": onlinedoc,
                            "devmanagercodes": devmanagercodes,
                            "devmanagernames": devmanagernames,
                            "uiusercode": uiusercode,
                            "uievaluateworktime": uievaluateworktime,
                            "evaluateworktime": evaluateworktime,
                            "submitdept": submitdept,
                            "submituser": submituser,
                            "modelcode": modelcode,
                            "notAuditList": notAuditList,
                            "auditinfo": auditinfo,
                            "auditstate": auditstate,
                        };
                        initData(colselectArr);
                    } else {
                        mainModel.alertMessage(data.MSG);
                    }
                },
                error: function (data) {
                    mainModel.ajaxerror(data, curModel);
                    //是否显示正在加载数据
                    if (swModel["platformmng"]) {
                        swModel["platformmng"].showloadimg("none");
                    }
                }
            })
        };

        //按键监听
        /*document.addEventListener("keydown", function (event) {
            if (event.key === "ArrowLeft"/!* || event.key === "ArrowUp"*!/) {
                console.log("左箭头被按下");
                if (requestEnterDialog.isTestManager === "t") {
                    requestEnterDialog.lastAuditRequest();
                } else {
                    requestEnterDialog.lastRequest();
                }
            } else if (event.key === "ArrowRight"/!* || event.key === "ArrowDown"*!/) {
                console.log("右箭头被按下");
                if (requestEnterDialog.isTestManager === "t") {
                    requestEnterDialog.nextAuditRequest();
                } else {
                    requestEnterDialog.nextRequest();
                }
            }
        });*/

        requestEnterDialog.registerbutton = {
            "modelname": "requestEnterDialog",
            "searchfunc": "",
            "newfunc": "",
            "savefunc": requestEnterDialog.saveGeplace
        };
        $.extend(swModel.buttonkey, requestEnterDialog.registerbutton);
        //按钮注册为公用样式---将按钮对象放入数组，然后调用方法
        if (window.sysconfig && window.sysconfig.buttoncssobj && window.sysconfig.buttoncssobj !== "") {
            var buttarr = [];
            curModel.find('.requestEnterDialog-queding button').each(function (i, o) {
                buttarr.push($(this));
            });
            sysconfig.changebuttfunc(buttarr);
        }
    }

    //翻页
    requestEnterDialog.nextpage = function () {
        swModel.getNextPagePara(requestEnterDialog.para);
        requestEnterDialog.search("");
    }
    requestEnterDialog.previouspage = function () {
        swModel.getPreviousPagePara(requestEnterDialog.para);
        requestEnterDialog.search("");
    }
    requestEnterDialog.firstpage = function () {
        swModel.getFirstPagePara(requestEnterDialog.para);
        requestEnterDialog.search("");
    }
    requestEnterDialog.endpage = function () {
        swModel.getEndPagePara(requestEnterDialog.para);
        requestEnterDialog.search("");
    }
    requestEnterDialog.gotopage = function (obj) {
        swModel.getGotoPagePara(requestEnterDialog.para, obj.currentPage);
        requestEnterDialog.search("");
    }

    $.extend(swModel, {"requestEnterDialog": requestEnterDialog});
})(window);

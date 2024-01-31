package cn.split.controller.html;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.ModelAndView;

/**
 * 数字计算页面
 *
 * @author Administrator
 */
@RestController
@RequestMapping("/split/html")
public class FigureSplitSumHtml {

    @GetMapping("/list")
    public ModelAndView splitSumList() {
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.setViewName("/views/splitsum.html");
        return modelAndView;
    }

    @GetMapping("/list2")
    public ModelAndView splitSumList2() {
        ModelAndView modelAndView = new ModelAndView();
        modelAndView.setViewName("/views/splitsum2.html");
        return modelAndView;
    }
}

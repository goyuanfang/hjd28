package com.supcon.orchid.DaJinCustom.controllers;

   import com.supcon.orchid.DaJinCustom.services.CardLocationService;
import com.supcon.orchid.DaJinCustom.services.CustomDaJinTaskService;
import com.supcon.orchid.DaJinCustom.services.CustomDaJinTwoGatesService;
import com.supcon.orchid.DaJinCustom.util.CommConst;
import com.supcon.orchid.DaJinCustom.vo.DeptVO;
import com.supcon.orchid.DaJinCustom.vo.FilterVo;
import com.supcon.orchid.DaJinCustom.vo.PersonFilterVO;
import com.supcon.orchid.DaJinCustom.vo.PersonLocationRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import com.supcon.supfusion.systemconfig.api.tenantconfig.annotation.ClassSystemConfigAnno; 
import javax.servlet.http.HttpServletResponse;
import java.sql.*;
import java.util.List;
import java.util.Objects;

@Controller
@ClassSystemConfigAnno
public class CustomDaJinUniteController {

    @Autowired
    private CustomDaJinTwoGatesService twoGatesService;
    @Autowired
    private CustomDaJinTaskService taskService;

    @Autowired
    private CardLocationService cardLocationService;

    private static final String WS_URL = "/inter-api/ws/v1/notice/%s";

   @Value("${DaJinCustom/DaJinCustom.driver:}")
    private String driver;
    @Value("${DaJinCustom/DaJinCustom.dbUrl:}")
    private String dbUrl;
    @Value("${DaJinCustom/DaJinCustom.userName:}")
    private String userName;
    @Value("${DaJinCustom/DaJinCustom.password:}")
    private String password;



 @ResponseBody
    @GetMapping("/DaJinCustom/twoGates/test")
    public String test() throws ClassNotFoundException, SQLException {
        Class.forName(driver);
        Connection connection = DriverManager.getConnection(dbUrl, userName, password);

        String sql = "select count(*) from VW_PersonStatisList";
        PreparedStatement preparedStatement = connection.prepareStatement(sql);

        ResultSet resultSet = preparedStatement.executeQuery();
        String result = "";
        while (resultSet.next()) {
            result += resultSet.getInt(1);
        }
        preparedStatement.close();
        connection.close();
        return result;
        // return resultSet.toString();
    } 




	

    /**
     * 获取二道门信息
     *
     * @return
     */
    @ResponseBody
    @GetMapping("/DaJinCustom/twoGates/findGatesPersonInfo")
    public List<DeptVO> findGatesPersonInfo() {
        return twoGatesService.findGatesPersonInfo();
    }

	/**
     * 获取二道门内的人员定位卡SN
     *
     * @return
     */
    @PostMapping("/public/DaJinCustom/twoGates/findPersonInGate")
    @ResponseBody
    public List<String> findPersonInGate() {
        return twoGatesService.findPersonInGate();
    }

    /**
     * 获取人员二道门定位信息
     *
     * @return
     */
    @ResponseBody
    @PostMapping("/DaJinCustom/twoGates/findPersonLocation")
    public List<DeptVO> findPersonLocation(@RequestBody PersonLocationRequest req) {
        return twoGatesService.findPersonLocation(req);
    }


    /**
     * 同步卡片定位信息
     */
    @GetMapping("/DaJinCustom/twoGates/sysCardLocation")
    @ResponseBody
    public void sysCardLocation() {
        cardLocationService.synCardLocation();
    }


    /**
     * 消息中心地址获取
     *
     * @return
     */
    @GetMapping("/DaJinCustom/msgCtr/getWsAddress")
    @ResponseBody
    public String getWsAddress() {
        return String.format(WS_URL, CommConst.WS_CHANNEL);
    }

    @GetMapping("/DaJinCustom/msgCtr/subscribe")
    @ResponseBody
    public void subscribe() {
        taskService.subscribe();
    }



    /**
     * 地图根据二道门过滤
     *
     * @param vo
     * @return
     * @throws Exception
     */
    @ResponseBody
    @PostMapping("/DaJinCustom/location/filterLocationSn")
    public PersonFilterVO filterLocationSn(@RequestBody FilterVo vo) throws Exception {
        return twoGatesService.filterLocationSn(vo.getSn());
    }

    @GetMapping("/DaJinCustom/twoGates/exportExcel")
    public void exportExcel(@RequestParam(required = false) String cardSn, @RequestParam(required = false) Boolean gates, @RequestParam(required = false) Boolean location, @RequestParam(required = false) String locationSn, @RequestParam(required = false) String name, @RequestParam(required = false) String deptName, @RequestParam(required = false) Boolean battery, HttpServletResponse response) {
        PersonLocationRequest req = new PersonLocationRequest();
        if (Objects.nonNull(cardSn) && !"null".equals(cardSn)) {
            req.setCardSn(cardSn);
        }
        if (Objects.nonNull(gates)) {
            req.setGates(gates);
        }
        if (Objects.nonNull(location)) {
            req.setLocation(location);
        }
        if (Objects.nonNull(locationSn) && !"null".equals(locationSn)) {
            req.setLocationSn(locationSn);
        }
        if (Objects.nonNull(name)) {
            req.setName(name);
        }
        if (Objects.nonNull(deptName)) {
            req.setDeptName(deptName);
        }
        if (Objects.nonNull(battery) && !"null".equals(battery)) {
            req.setBattery(battery);
        }

        twoGatesService.exportExcel(req, response);
    }
    

}

// Groovy 校验脚本 - limitConfig 配置校验

// 校验数字范围格式（单个或范围）
String validateNumberRange(String rangeStr, boolean allowSingleNumber) {
    if (!rangeStr || rangeStr.trim().isEmpty()) {
        return null
    }
    def trimmed = rangeStr.trim()
    
    // 检查是否包含中文
    if (trimmed =~ /[\u4e00-\u9fa5]/) {
        return "格式要求：不能使用中文，正确示例：18-65"
    }
    
    // 单个数字
    if (allowSingleNumber && trimmed.matches(/^\d+$/)) {
        return null
    }
    
    // 范围格式：min-max
    if (trimmed.matches(/^\d+-\d+$/)) {
        def parts = trimmed.split(/-/)
        def min = Integer.parseInt(parts[0])
        def max = Integer.parseInt(parts[1])
        if (min > max) {
            return "格式要求：最小值不能大于最大值，正确示例：18-65"
        }
        return null
    }
    
    return "格式要求：使用 - 连接两个数字，正确示例：18-65"
}

// 校验多个数字范围（支持多值）
String validateMultipleNumberRanges(String value) {
    if (!value || value.trim().isEmpty()) {
        return null
    }
    def trimmed = value.trim()
    
    // 检查中文逗号
    if (trimmed.contains("，")) {
        return "格式要求：必须使用英文逗号分隔，正确示例：18-25,55-110"
    }
    
    // 检查是否包含中文
    if (trimmed =~ /[\u4e00-\u9fa5]/) {
        return "格式要求：不能使用中文，正确示例：18-25,55-110"
    }
    
    def ranges = trimmed.split(/,/)
    for (def range : ranges) {
        def r = range.trim()
        if (r.isEmpty()) {
            return "格式要求：范围不能为空，正确示例：18-25,55-110"
        }
        
        // 单个数字或范围
        if (r.matches(/^\d+$/)) {
            // 单个数字，表示 1-N
            continue
        } else if (r.matches(/^\d+-\d+$/)) {
            def parts = r.split(/-/)
            def min = Integer.parseInt(parts[0])
            def max = Integer.parseInt(parts[1])
            if (min > max) {
                return "格式要求：最小值不能大于最大值，正确示例：18-65"
            }
        } else {
            return "格式要求：每个范围使用 - 连接两个数字，正确示例：18-25,55-110"
        }
    }
    return null
}

// 校验单个数字范围（不支持多值）
String validateSingleNumberRange(String value) {
    if (!value || value.trim().isEmpty()) {
        return null
    }
    def trimmed = value.trim()
    
    // 检查是否包含中文
    if (trimmed =~ /[\u4e00-\u9fa5]/) {
        return "格式要求：不能使用中文，正确示例：1-3"
    }
    
    // 检查是否包含逗号（多值）
    if (trimmed.contains(",")) {
        return "格式要求：不支持多值配置，正确示例：1-3"
    }
    
    // 单个数字
    if (trimmed.matches(/^\d+$/)) {
        return null
    }
    
    // 范围格式
    return validateNumberRange(trimmed, true)
}

// 校验证件类型
String validateIdType(String idType) {
    def validTypes = ["NI", "PP", "OT", "HX", "TB", "GA"]
    return validTypes.contains(idType) ? null : "格式要求：证件类型必须是 NI、PP、OT、HX、TB、GA 之一"
}

// 校验证件类型列表（逗号分隔，支持多值）
String validateIdTypeList(String value) {
    if (!value || value.trim().isEmpty()) {
        return null
    }
    def trimmed = value.trim()
    
    // 检查中文逗号
    if (trimmed.contains("，")) {
        return "格式要求：必须使用英文逗号分隔，正确示例：NI,PP,OT"
    }
    
    def types = trimmed.split(/,/)
    for (def type : types) {
        def t = type.trim()
        if (t.isEmpty()) {
            return "格式要求：证件类型不能为空，正确示例：NI,PP,OT"
        }
        def err = validateIdType(t)
        if (err) {
            return err
        }
    }
    return null
}

// 校验省份码
boolean isValidProvinceCode(String code) {
    def validCodes = ["11", "12", "13", "14", "15", "21", "22", "23", "31", "32", "33", "34", "35", "36", "37", 
                      "41", "42", "43", "44", "45", "46", "50", "51", "52", "53", "54", "61", "62", "63", "64", "65"]
    return validCodes.contains(code)
}

// 校验身份证省份限制
String validateProvinceRestriction(String value) {
    if (!value || value.trim().isEmpty()) {
        return null
    }
    def trimmed = value.trim()
    
    // 检查中文逗号
    if (trimmed.contains("，")) {
        return "格式要求：必须使用英文逗号分隔，正确示例：11,12,31"
    }
    
    // 黑名单格式
    if (trimmed.startsWith("ALL!:")) {
        def codes = trimmed.substring(5).trim()
        if (codes.isEmpty()) {
            return "格式要求：黑名单格式为 ALL!:省份码，正确示例：ALL!:11,12"
        }
        def codeList = codes.split(/,/)
        for (def code : codeList) {
            def c = code.trim()
            if (c.isEmpty()) {
                return "格式要求：省份码不能为空，正确示例：ALL!:11,12"
            }
            if (!isValidProvinceCode(c)) {
                return "格式要求：省份码必须是有效的身份证前两位数字，正确示例：11,12,31"
            }
        }
        return null
    }
    
    // 白名单格式
    def codes = trimmed.split(/,/)
    for (def code : codes) {
        def c = code.trim()
        if (c.isEmpty()) {
            return "格式要求：省份码不能为空，正确示例：11,12,31"
        }
        if (!isValidProvinceCode(c)) {
            return "格式要求：省份码必须是有效的身份证前两位数字，正确示例：11,12,31"
        }
    }
    return null
}

// 校验性别
String validateGender(String value) {
    if (!value || value.trim().isEmpty()) {
        return null
    }
    def trimmed = value.trim()
    
    // 检查是否包含逗号（多值）
    if (trimmed.contains(",")) {
        return "格式要求：不支持多值配置，只能填写 M 或 F"
    }
    
    if (trimmed == "M" || trimmed == "F") {
        return null
    }
    return "格式要求：只能填写 M（男）或 F（女）"
}

// 校验单个数字
String validateSingleNumber(String value) {
    if (!value || value.trim().isEmpty()) {
        return null
    }
    def trimmed = value.trim()
    
    // 检查是否包含逗号（多值）
    if (trimmed.contains(",")) {
        return "格式要求：不支持多值配置，只能填写单个数字"
    }
    
    if (trimmed.matches(/^\d+$/)) {
        return null
    }
    return "格式要求：只能填写单个数字，正确示例：1"
}

// 校验枚举值（手机号校验）
String validateMobileEnum(String value) {
    if (!value || value.trim().isEmpty()) {
        return null
    }
    def trimmed = value.trim()
    def validValues = ["PASSENGER_MOBILE_REQUIRED", "PASSENGER_MULTI_DIFFERENT_ALL_MOBILE_REQUIRED"]
    if (validValues.contains(trimmed)) {
        return null
    }
    return "格式要求：必须是 PASSENGER_MOBILE_REQUIRED 或 PASSENGER_MULTI_DIFFERENT_ALL_MOBILE_REQUIRED"
}

// 校验用户画像标签（支持 :0 或 :1 后缀）
String validateUserPortraitTag(String value) {
    if (!value || value.trim().isEmpty()) {
        return null
    }
    def trimmed = value.trim()
    
    // 检查是否包含逗号（多值）
    if (trimmed.contains(",")) {
        return "格式要求：不支持多值配置，只能配置单个标签名"
    }
    
    // 检查格式：标签名 或 标签名:0 或 标签名:1
    if (trimmed.matches(/^[^:]+$/) || trimmed.matches(/^[^:]+:0$/) || trimmed.matches(/^[^:]+:1$/)) {
        return null
    }
    return "格式要求：标签名或标签名:类型（类型为0或1），正确示例：business_cardno_passengername_qunar_dkh 或 tag:1"
}

// 校验性别年龄限制（M,18 或 F,20）
String validateGenderAgeRestriction(String value) {
    if (!value || value.trim().isEmpty()) {
        return null
    }
    def trimmed = value.trim()
    
    // 检查中文逗号
    if (trimmed.contains("，")) {
        return "格式要求：必须使用英文逗号分隔，正确示例：M,18"
    }
    
    // 检查是否包含多个逗号（多值）
    def commaCount = trimmed.count(",")
    if (commaCount > 1) {
        return "格式要求：不支持多值配置，格式为 性别,年龄，正确示例：M,18"
    }
    
    def parts = trimmed.split(/,/)
    if (parts.length != 2) {
        return "格式要求：格式为 性别,年龄，正确示例：M,18"
    }
    
    def gender = parts[0].trim()
    def age = parts[1].trim()
    
    if (gender != "M" && gender != "F") {
        return "格式要求：性别只能填 M（男）或 F（女），正确示例：M,18"
    }
    
    if (!age.matches(/^\d+$/)) {
        return "格式要求：年龄必须是数字，正确示例：M,18"
    }
    
    return null
}

// 校验证件类型性别年龄限制（NI;F,55-110;M,60-110）
String validateIdTypeGenderAgeRestriction(String value) {
    if (!value || value.trim().isEmpty()) {
        return null
    }
    def trimmed = value.trim()
    
    // 检查中文分号或逗号
    if (trimmed.contains("；") || trimmed.contains("，")) {
        return "格式要求：必须使用英文分号和逗号，正确示例：NI;F,55-110;M,60-110"
    }
    
    def parts = trimmed.split(/;/)
    if (parts.length < 2) {
        return "格式要求：格式为 证件类型;性别,年龄范围，正确示例：NI;F,55-110;M,60-110"
    }
    
    // 第一部分：证件类型
    def idType = parts[0].trim()
    def idTypeErr = validateIdType(idType)
    if (idTypeErr) {
        return "格式要求：证件类型必须是 NI、PP、OT、HX、TB、GA 之一，正确示例：NI;F,55-110;M,60-110"
    }
    
    // 后续部分：性别,年龄范围
    for (def i = 1; i < parts.length; i++) {
        def part = parts[i].trim()
        if (part.isEmpty()) {
            return "格式要求：性别和年龄范围不能为空，正确示例：NI;F,55-110;M,60-110"
        }
        
        def genderAgeParts = part.split(/,/)
        if (genderAgeParts.length != 2) {
            return "格式要求：格式为 性别,年龄范围，正确示例：NI;F,55-110;M,60-110"
        }
        
        def gender = genderAgeParts[0].trim()
        def ageRange = genderAgeParts[1].trim()
        
        if (gender != "M" && gender != "F") {
            return "格式要求：性别只能填 M（男）或 F（女），正确示例：NI;F,55-110;M,60-110"
        }
        
        // 校验年龄范围
        def ageRangeErr = validateNumberRange(ageRange, false)
        if (ageRangeErr) {
            return "格式要求：年龄范围使用 - 连接两个数字，正确示例：NI;F,55-110;M,60-110"
        }
    }
    
    return null
}

// 校验逗号分隔的字符串列表（支持多值）
String validateCommaSeparatedList(String value) {
    if (!value || value.trim().isEmpty()) {
        return null
    }
    def trimmed = value.trim()
    
    // 检查中文逗号
    if (trimmed.contains("，")) {
        return "格式要求：必须使用英文逗号分隔，正确示例：promotion1,promotion2"
    }
    
    def items = trimmed.split(/,/)
    for (def item : items) {
        if (item.trim().isEmpty()) {
            return "格式要求：列表项不能为空，正确示例：promotion1,promotion2"
        }
    }
    return null
}

// 校验非空字符串
String validateNonEmptyString(String value) {
    if (!value || value.trim().isEmpty()) {
        return null
    }
    return null
}

// 校验单个字符串（不支持多值）
String validateSingleString(String value) {
    if (!value || value.trim().isEmpty()) {
        return null
    }
    def trimmed = value.trim()
    
    // 检查是否包含逗号（多值）
    if (trimmed.contains(",")) {
        return "格式要求：不支持多值配置，只能填写单个字符串"
    }
    
    return null
}

// 主校验方法
String validate_limitConfig(Object value, Map data) {
    if (value == null) {
        return null
    }
    
    def limitConfig = value.toString().trim()
    def ruleType = data.ruleType
    
    if (ruleType == null) {
        return null
    }
    
    def ruleTypeInt = ruleType instanceof Integer ? ruleType : (ruleType.toString().isNumber() ? Integer.parseInt(ruleType.toString()) : null)
    
    if (ruleTypeInt == null) {
        return null
    }
    
    String error = null
    
    switch (ruleTypeInt) {
        case 2: // 乘机人数限制 - 数字范围，支持多值
            error = validateMultipleNumberRanges(limitConfig)
            break
        case 5: // 证件限制 - 逗号分隔，支持多值
            error = validateIdTypeList(limitConfig)
            break
        case 6: // 年龄限制 - 数字范围，支持多值
            error = validateMultipleNumberRanges(limitConfig)
            break
        case 11: // 身份证省份限制 - 逗号分隔或黑名单，支持多值
            error = validateProvinceRestriction(limitConfig)
            break
        case 12: // 性别限制 - 单个字母，不支持多值
            error = validateGender(limitConfig)
            break
        case 13: // 至少一人是身份证限制 - 开关类型
            // 不填或填空表示不启用，填1表示启用，任意非空字符串都可以
            break
        case 14: // 乘机人必须都是成人限制 - 任意非空字符串
            break
        case 15: // 儿童最大数量限制 - 数字范围，不支持多值
            error = validateSingleNumberRange(limitConfig)
            break
        case 16: // 成人儿童比例限制 - 单个数字，不支持多值
            error = validateSingleNumber(limitConfig)
            break
        case 17: // 至少一人满足年龄限制 - 数字范围，支持多值
            error = validateMultipleNumberRanges(limitConfig)
            break
        case 18: // 学生票本人购买限制 - 任意非空字符串
            break
        case 19: // 学生票年龄限制 - 任意非空字符串
            break
        case 20: // 学生票认证方式限制 - 任意非空字符串
            break
        case 21: // 用户画像限制 - 标签名或标签名:类型，不支持多值
            error = validateUserPortraitTag(limitConfig)
            break
        case 22: // 非实名认证限制 - 单个字符串
            error = validateSingleString(limitConfig)
            break
        case 23: // 非航司会员限制 - 单个字符串
            error = validateSingleString(limitConfig)
            break
        case 24: // 返程优惠券限制 - 单个字符串
            error = validateSingleString(limitConfig)
            break
        case 38: // 至少一人满足性别年龄限制 - 逗号分隔两字段，不支持多值
            error = validateGenderAgeRestriction(limitConfig)
            break
        case 39: // 乘机人手机号校验 - 枚举值
            error = validateMobileEnum(limitConfig)
            break
        case 41: // 深航新客代金券校验 - 逗号分隔，支持多值
            error = validateCommaSeparatedList(limitConfig)
            break
        case 42: // 成人数量限制 - 数字范围，不支持多值
            error = validateSingleNumberRange(limitConfig)
            break
        case 43: // 新生校验 - 单个字符串
            error = validateSingleString(limitConfig)
            break
        case 53: // 学生身份实时校验限制 - 单个字符串
            error = validateSingleString(limitConfig)
            break
        case 55: // 证件类型性别年龄限制 - 分号分隔多字段，支持多值
            error = validateIdTypeGenderAgeRestriction(limitConfig)
            break
        case 56: // 乘机人必须包含实名认证用户限制 - 单个字符串
            error = validateSingleString(limitConfig)
            break
        case 57: // 山东航优惠券同一用户只能使用一单 - 单个字符串
            error = validateSingleString(limitConfig)
            break
        case 58: // 学生票购买限制 - 任意非空字符串
            break
        case 59: // 根据用户画像校验手机号 - 单个字符串
            error = validateSingleString(limitConfig)
            break
        case 63: // 支持供应商投放复购类产品 - 任意非空字符串
            break
        case 64: // 报价超过预定时间 - 任意非空字符串
            break
        case 65: // 供应商不支持出婴儿报价限制 - 任意非空字符串
            break
        case 66: // 携程金融实名认证 - 任意非空字符串
            break
        case 67: // 航司特殊库存产品库存限制 - 任意非空字符串
            break
        case 68: // 配置的所有年龄段都要满足 - 数字范围，支持多值
            error = validateMultipleNumberRanges(limitConfig)
            break
        case 70: // 呼和浩特首飞限制 - 单个字符串
            error = validateSingleString(limitConfig)
            break
        case 71: // 返程特惠限制 - 任意非空字符串
            break
        default:
            // 未知的 ruleType，不校验
            break
    }
    
    return error
}

// 入口方法
Map validate(Map data) {
    def errors = [:]
    
    def e = validate_limitConfig(data.limitConfig, data)
    if (e) {
        errors.limitConfig = e
    }
    
    return errors
}

package com.mycompany.omnihomemanager;

/**

 * @author Arda KILIC
 */
public class AutomationRule {
    private String ruleName;
    private String ruleType; 
    private String triggerValue; 
    private String targetDeviceId; 
    private String targetAction; 

    public AutomationRule(String ruleName, String ruleType, String triggerValue, String targetDeviceId, String targetAction) {
        this.ruleName = ruleName;
        this.ruleType = ruleType;
        this.triggerValue = triggerValue;
        this.targetDeviceId = targetDeviceId;
        this.targetAction = targetAction;
    }

    
    public String getRuleName() { return ruleName; }
    public String getRuleType() { return ruleType; }
    public String getTriggerValue() { return triggerValue; }
    public String getTargetDeviceId() { return targetDeviceId; }
    public String getTargetAction() { return targetAction; }

   
    public void setRuleName(String ruleName) { this.ruleName = ruleName; }
    public void setRuleType(String ruleType) { this.ruleType = ruleType; }
    public void setTriggerValue(String triggerValue) { this.triggerValue = triggerValue; }
    public void setTargetDeviceId(String targetDeviceId) { this.targetDeviceId = targetDeviceId; }
    public void setTargetAction(String targetAction) { this.targetAction = targetAction; }

    @Override
    public String toString() {
        if (ruleType.equals("TIME")) {
            return ruleName + " [Time " + triggerValue + " -> ID:" + targetDeviceId + " " + targetAction + "]";
        } else {
            return ruleName + " [" + triggerValue + " trigger -> ID:" + targetDeviceId + " " + targetAction + "]";
        }
    }
}
// Generated from openapi.json by `npm run api:types`: do not edit.

export interface paths {
    "/api-tokens": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * List the API tokens
         * @description Lists the API tokens (never their values), in their brief view by default. Required permission level: admin (1000).
         */
        get: operations["listApiTokens"];
        put?: never;
        /**
         * Create an API token
         * @description Creates an API token, with a random value or the one given (32 alphanumeric characters). The value is in the answer, and ONLY in that answer: Netshot only keeps a hash of it, so it can't be read afterwards. The token never expires, unless an expiration date is given. Required permission level: admin (1000).
         */
        post: operations["createApiToken"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/api-tokens/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Get an API token
         * @description Gets an API token, without its value. Required permission level: admin (1000).
         */
        get: operations["getApiToken"];
        put?: never;
        post?: never;
        /**
         * Delete an API token
         * @description Deletes an API token, which can't authenticate anymore. Required permission level: admin (1000).
         */
        delete: operations["deleteApiToken"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/auth/me/password": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Change own password
         * @description Changes the password of the current user, who must be a local user (not an API token, nor a user authenticated by an identity provider). The current password must be given, and the new one must comply with the password policy (400 otherwise). Required permission level: read-only (10).
         */
        post: operations["changePassword"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/auth/me": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Get the current user
         * @description Gets the principal the request is authenticated as: kind USER for the user of a session or of a JWT access token, API_TOKEN for an API token (which has no user name), with the authentication method, the permission level and its role. Required permission level: read-only (10).
         */
        get: operations["getMe"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/auth/session": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Get the current session
         * @description Gets the session identified by the session cookie: its user, when it was created and its idle timeout. Answers 401 if the request is not authenticated, and 404 if it is authenticated otherwise than by a session (API token, JWT access token): use GET /auth/me for the principal of any request. Required permission level: read-only (10).
         */
        get: operations["getSession"];
        put?: never;
        /**
         * Log in
         * @description Logs in with a username and a password, or an OIDC authorization code with its redirect URI, and creates a session: the session cookie is set in the response, and the previous session of the client (if any) is dropped. Answers 201 with the session. A wrong user name, password or code is a 401, which drops the previous session too (the other errors leave it as it is). An expired password is a 403 (give a newPassword to change it while logging in); a new password which does not comply with the password policy is a 400. Useless when using API tokens. No authentication is needed.
         */
        post: operations["login"];
        /**
         * Log out
         * @description Terminates the session identified by the session cookie. Always answers 204, even without a session (the operation is idempotent). For a user who logged in through an identity provider (not a local user), when OIDC is available, the X-OIDC-EndSessionEndpoint header gives the IdP endpoint the client can send the user to, to end the session there too. No authentication is needed.
         */
        delete: operations["logout"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/compliance-results/stats": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Count the compliance results
         * @description Counts the compliance results matching the filters of the list, by the values of up to two fields (groupBy) and/or by time bucket (interval, on checkDate by default). A result is counted once per group of its device. Required permission level: read-only (10).
         */
        get: operations["getComplianceResultStats"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/compliance-results": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * List the compliance results
         * @description Lists the results of the last compliance checks, one per device and rule (a rule never checked on a device has no result here), with the exemption of the device from the rule. Filters: device, deviceName, mgmtDomain and group (of the device), rule, ruleName, policy, policyName, result, checkDate, exemptionExpirationDate; q searches the device, rule and policy names. Required permission level: read-only (10).
         */
        get: operations["listComplianceResults"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/devices/{id}/compliance-results": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * List the compliance results of a device
         * @description Lists the rules of the policies applying to a device (through its groups) with the result of their last check (none if never checked) and the exemption of the device (the list across devices only has the checked ones). Filters: rule, ruleName, policy, policyName, result, checkDate, exemptionExpirationDate. Required permission level: read-only (10).
         */
        get: operations["listDeviceComplianceResults"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/compliance/hardware-rules": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * List the hardware rules
         * @description Lists the hardware compliance rules, in their brief view by default. Required permission level: read-only (10).
         */
        get: operations["listHardwareRules"];
        put?: never;
        /**
         * Create a hardware rule
         * @description Creates a hardware compliance rule: the end-of-sale and end-of-life dates of the modules it matches. Required permission level: read-write (100).
         */
        post: operations["createHardwareRule"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/compliance/hardware-rules/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Get a hardware rule
         * @description Gets a hardware compliance rule. Required permission level: read-only (10).
         */
        get: operations["getHardwareRule"];
        /**
         * Replace a hardware rule
         * @description Replaces the definition of a hardware rule. With If-Match, the rule must still be at the given revision (ETag). Required permission level: read-write (100).
         */
        put: operations["replaceHardwareRule"];
        post?: never;
        /**
         * Delete a hardware rule
         * @description Deletes a hardware rule. With If-Match, the rule must still be at the given revision (ETag). Required permission level: read-write (100).
         */
        delete: operations["deleteHardwareRule"];
        options?: never;
        head?: never;
        /**
         * Update a hardware rule
         * @description Changes some properties of a hardware rule (JSON merge patch, RFC 7396). With If-Match, the rule must still be at the given revision (ETag). Required permission level: read-write (100).
         */
        patch: operations["updateHardwareRule"];
        trace?: never;
    };
    "/compliance/policies": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * List the compliance policies
         * @description Lists the compliance policies, in their brief view by default. The targetGroup filter gives the policies applying to a group. Required permission level: read-only (10).
         */
        get: operations["listPolicies"];
        put?: never;
        /**
         * Create a compliance policy
         * @description Creates a compliance policy, without rules. Required permission level: read-write (100).
         */
        post: operations["createPolicy"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/compliance/policies/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Get a compliance policy
         * @description Gets a compliance policy, with its target groups (its rules are listed by GET /compliance/rules?policy={id}). Required permission level: read-only (10).
         */
        get: operations["getPolicy"];
        /**
         * Replace a compliance policy
         * @description Replaces the name and the target groups of a policy. The compliance results of the devices of a group removed from the policy are deleted. With If-Match, the policy must still be at the given revision (ETag). Required permission level: read-write (100).
         */
        put: operations["replacePolicy"];
        post?: never;
        /**
         * Delete a compliance policy
         * @description Deletes a policy, with its rules, their exemptions and results. With If-Match, the policy must still be at the given revision (ETag). Required permission level: read-write (100).
         */
        delete: operations["deletePolicy"];
        options?: never;
        head?: never;
        /**
         * Update a compliance policy
         * @description Changes some properties of a policy (JSON merge patch, RFC 7396). With If-Match, the policy must still be at the given revision (ETag). Required permission level: read-write (100).
         */
        patch: operations["updatePolicy"];
        trace?: never;
    };
    "/compliance/policies/{id}/rules": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * List the rules of a policy
         * @description Lists the rules of a policy, as the rule list filtered on the policy (same parameters). Required permission level: read-only (10).
         */
        get: operations["listPolicyRules"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/compliance/rules": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * List the compliance rules
         * @description Lists the compliance rules of all the policies, in their brief view by default (the type, TEXT, JAVASCRIPT or PYTHON, tells which other properties a rule has). Required permission level: read-only (10).
         */
        get: operations["listRules"];
        put?: never;
        /**
         * Create a compliance rule
         * @description Creates a rule in a policy (required). A script rule without script gets the template script; the rule is disabled unless enabled is true. Required permission level: read-write (100).
         */
        post: operations["createRule"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/compliance/rules/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Get a compliance rule
         * @description Gets a compliance rule: its type tells its properties. Its exemptions have their own list. Required permission level: read-only (10).
         */
        get: operations["getRule"];
        /**
         * Replace a compliance rule
         * @description Replaces the definition of a rule (its type and its policy can't change; its exemptions are unchanged). With If-Match, the rule must still be at the given revision (ETag). Required permission level: read-write (100).
         */
        put: operations["replaceRule"];
        post?: never;
        /**
         * Delete a compliance rule
         * @description Deletes a rule, with its exemptions and results. With If-Match, the rule must still be at the given revision (ETag). Required permission level: read-write (100).
         */
        delete: operations["deleteRule"];
        options?: never;
        head?: never;
        /**
         * Update a compliance rule
         * @description Changes some properties of a rule (JSON merge patch, RFC 7396). With If-Match, the rule must still be at the given revision (ETag). Required permission level: read-write (100).
         */
        patch: operations["updateRule"];
        trace?: never;
    };
    "/compliance/rules/{id}/exemptions": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * List the exemptions of a rule
         * @description Lists the devices exempted from a rule, with the date their exemption ends. Filters: device, expirationDate. Required permission level: read-only (10).
         */
        get: operations["listExemptions"];
        /**
         * Replace the exemptions of a rule
         * @description Replaces the whole set of devices exempted from a rule (an empty list removes them all), and answers the whole new set. The list of the exemptions, read whole (limit=0), can be modified and sent back. The exemptions are part of the rule: the revision of the rule is incremented (it is the ETag of the answer); with If-Match, the rule must still be at the given revision (ETag). Required permission level: read-write (100).
         */
        put: operations["replaceExemptions"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/compliance/rules/test": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Test a compliance rule
         * @description Checks a rule definition (which isn't stored) against a device, without any side effect, and answers the result, with what the check logged. A device without configuration gives a NOTAPPLICABLE result. Required permission level: read-write (100).
         */
        post: operations["testRule"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/compliance/software-rules": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * List the software rules
         * @description Lists the software compliance rules, in the order they are checked in by default (priority is the position of the rule, from 1). Required permission level: read-only (10).
         */
        get: operations["listSoftwareRules"];
        put?: never;
        /**
         * Create a software rule
         * @description Creates a software rule, at the given priority (position) or as the last one. Required permission level: read-write (100).
         */
        post: operations["createSoftwareRule"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/compliance/software-rules/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Get a software rule
         * @description Gets a software compliance rule, with its position (priority) among the rules. Required permission level: read-only (10).
         */
        get: operations["getSoftwareRule"];
        /**
         * Replace a software rule
         * @description Replaces the definition of a software rule. A priority moves the rule to that position (the other rules shift); without priority the rule keeps its position. With If-Match, the rule must still be at the given revision (ETag). Required permission level: read-write (100).
         */
        put: operations["replaceSoftwareRule"];
        post?: never;
        /**
         * Delete a software rule
         * @description Deletes a software rule (the rules after it move up). With If-Match, the rule must still be at the given revision (ETag). Required permission level: read-write (100).
         */
        delete: operations["deleteSoftwareRule"];
        options?: never;
        head?: never;
        /**
         * Update a software rule
         * @description Changes some properties of a software rule (JSON merge patch, RFC 7396), possibly its priority (position). With If-Match, the rule must still be at the given revision (ETag). Required permission level: read-write (100).
         */
        patch: operations["updateSoftwareRule"];
        trace?: never;
    };
    "/configs/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Get a configuration
         * @description Gets a configuration with its attributes. The long texts and files are not inlined: the attributes give the url to download them. Required permission level: read-only (10).
         */
        get: operations["getConfig"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/configs/{id}/diff": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Compare a configuration with another one
         * @description Compares the configuration (the revised one) with another one (the original one, given by with, by default the one gathered just before it on the same device, or an empty configuration if it is the first). The configurations must be of the same type of device. The configurations are written in their brief view unless expanded (expand=original,revised). Required permission level: read-only (10).
         */
        get: operations["getConfigDiff"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/configs/{id}/items/{item}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Download an item of a configuration
         * @description Downloads a long text item (text/plain, UTF-8) or a file item (application/octet-stream) of a configuration, as an attachment. 404 if the configuration has no such item, or not a downloadable one (a short value), or if it has no content. Required permission level: read-only (10).
         */
        get: operations["getConfigItem"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/configs/stats": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Count the configurations
         * @description Counts the configurations (the configuration changes) matching the filters of the configuration list, by the values of up to two fields (groupBy) and/or by time bucket (interval, on changeDate). Required permission level: read-only (10).
         */
        get: operations["getConfigStats"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/configs": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * List the configurations
         * @description Lists the configurations of all the devices, in their brief view by default (device, date, author), the latest first. The attributes are only there in the full view (or with fields=attributes), and never hold the long texts and files: download them from their url. The filters on domain and group apply to the device of the configuration. Required permission level: read-only (10).
         */
        get: operations["listConfigs"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/devices/{id}/configs": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * List the configurations of a device
         * @description Lists the configurations of a device, as the configuration list filtered on the device (same parameters), the latest first. Required permission level: read-only (10).
         */
        get: operations["listDeviceConfigs"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/credential-sets": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * List the credential sets
         * @description Lists the global credential sets, in their brief view by default. The credential sets specific to a device access are left out, unless the deviceSpecific filter is given (deviceSpecific=true lists only those, deviceSpecific=false only the global ones). The secrets are never returned. Required permission level: read-only (10).
         */
        get: operations["listCredentialSets"];
        put?: never;
        /**
         * Create a credential set
         * @description Creates a global credential set. The secrets the type needs must be given, by value or as a location in a Vault instance. Required permission level: admin (1000).
         */
        post: operations["createCredentialSet"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/credential-sets/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Get a credential set
         * @description Gets a credential set. The secrets are never returned, only whether they are set. Required permission level: read-only (10).
         */
        get: operations["getCredentialSet"];
        /**
         * Replace a credential set
         * @description Replaces the definition of a global credential set (its type can't change). A username, secret or Vault location left out is unchanged; a secret set to null is cleared (which the secrets the type needs refuse). With If-Match, the credential set must still be at the given revision (ETag). Required permission level: admin (1000).
         */
        put: operations["replaceCredentialSet"];
        post?: never;
        /**
         * Delete a credential set
         * @description Deletes a global credential set, even if it is in use: the device accesses and the tasks using it lose it. With If-Match, the credential set must still be at the given revision (ETag). Required permission level: admin (1000).
         */
        delete: operations["deleteCredentialSet"];
        options?: never;
        head?: never;
        /**
         * Update a credential set
         * @description Changes some properties of a global credential set (JSON merge patch, RFC 7396). The usernames and secrets are unchanged unless the patch gives them (or a Vault location replacing them). With If-Match, the credential set must still be at the given revision (ETag). Required permission level: admin (1000).
         */
        patch: operations["updateCredentialSet"];
        trace?: never;
    };
    "/device-drivers": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * List the device drivers
         * @description Lists the device drivers loaded by the server, in their brief view by default (name, description). View full adds the version, attributes, options, accesses... Items have no id nor url: the name is what the other objects refer to. Required permission level: read-only (10).
         */
        get: operations["listDeviceDrivers"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/device-drivers/reload": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Reload the device drivers
         * @description Reloads the device drivers from their sources (the driver files), on this server and the other members of the cluster. A driver which can't be loaded is left out (see the logs). Required permission level: admin (1000).
         */
        post: operations["reloadDeviceDrivers"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/device-families": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * List the device families
         * @description Lists the distinct device families (driver and family) of the devices, with their number of devices. An aggregate: items have no id nor url. Required permission level: read-only (10).
         */
        get: operations["listDeviceFamilies"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/devices/{id}/interfaces": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * List the interfaces of a device
         * @description Lists the network interfaces of a device, in their brief view by default (name, description, enabled; view=full adds the addresses). Besides the filters on the fields, ipAddress (exact or net lookup) and macAddress filter on the addresses. Required permission level: read-only (10).
         */
        get: operations["listDeviceInterfaces"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/devices/{id}/modules": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * List the modules of a device
         * @description Lists the hardware modules of a device, in their brief view by default (slot, part number, serial number, removed): the current ones only. With includeRemoved=true, the modules removed from the device (kept for the history) too, flagged removed; with removed=true, the removed ones only. Required permission level: read-only (10).
         */
        get: operations["listDeviceModules"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/devices/{id}/check-compliance": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Check the compliance of a device
         * @description Creates a task which checks the configuration compliance of the device (as soon as possible by default). Answers 202 with the task, whose location is in the Location header. Required permission level: operator (50).
         */
        post: operations["checkCompliance"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/devices": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * List the devices
         * @description Lists the devices, in their brief view by default. Besides the filters on the fields, the query parameter takes a device search query (such as [Family] is "Cisco IOS" and [Location] contains "Paris"), and group, tag and compliant filter on the group membership, the tags and the configuration compliance. Like any list, it can be exported as CSV (Accept: text/csv) or Excel (Accept: application/vnd.openxmlformats-officedocument.spreadsheetml.sheet). With the Excel format, the include parameter writes a workbook with more sheets for the matching devices (the Devices sheet having the columns of the list, as selected by view, fields and omit). Required permission level: read-only (10).
         */
        get: operations["listDevices"];
        put?: never;
        /**
         * Add a device
         * @description Adds a device, asynchronously: answers 202 with the task doing the work, whose location is in the Location header. Without a driver, a task discovers the type of the device and the device is only created if the discovery succeeds (an SNMP community is needed). With a driver, the device is created immediately and a task takes its first snapshot. Required permission level: read-write (100).
         */
        post: operations["createDevice"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/devices/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Get a device
         * @description Gets a device, with its attributes, accesses (without their secrets), tags and groups. Its interfaces, modules, configurations, diagnostic and compliance results have their own lists. Required permission level: read-only (10).
         */
        get: operations["getDevice"];
        /**
         * Replace a device
         * @description Replaces the editable properties of a device (status, management address and domain, comments, tags, options, accesses). The other properties are read only and ignored. The secrets of the credential sets specific to the device which are left out are kept. With If-Match, the device must still be at the given revision (ETag). Required permission level: read-write (100).
         */
        put: operations["replaceDevice"];
        post?: never;
        /**
         * Delete a device
         * @description Deletes a device, with its configurations and results. With If-Match, the device must still be at the given revision (ETag). Required permission level: read-write (100).
         */
        delete: operations["deleteDevice"];
        options?: never;
        head?: never;
        /**
         * Update a device
         * @description Changes some editable properties of a device (JSON merge patch, RFC 7396; a list such as the accesses is replaced as a whole). With If-Match, the device must still be at the given revision (ETag). Required permission level: read-write (100).
         */
        patch: operations["updateDevice"];
        trace?: never;
    };
    "/devices/stats": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Count the devices
         * @description Counts the devices matching the filters of the device list (and the query), by the values of up to two fields (groupBy) and/or by time bucket (interval, on creationDate by default). A device is counted once per value of a multivalued field (group, tag). Required permission level: read-only (10).
         */
        get: operations["getDeviceStats"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/devices/{id}/run-diagnostics": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Run the diagnostics of a device
         * @description Creates a task which runs the diagnostics of the device (as soon as possible by default). Answers 202 with the task, whose location is in the Location header. Required permission level: operator (50).
         */
        post: operations["runDiagnostics"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/devices/{id}/run-script": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Run a script on a device
         * @description Creates a task which runs a script on the device (as soon as possible by default): either a saved script (savedScript), or the text of a script with the driver it is written for (script and driver). Answers 202 with the task, whose location is in the Location header. Required permission level: execute-read-write (500).
         */
        post: operations["runScript"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/devices/{id}/snapshot": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Take a snapshot of a device
         * @description Creates a task which takes a snapshot of the device (as soon as possible by default). Answers 202 with the task, whose location is in the Location header. Required permission level: operator (50).
         */
        post: operations["takeSnapshot"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/device-tags": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * List the device tags
         * @description Lists the distinct tags attached to at least one device, with their number of devices. An aggregate: items have no id nor url. Required permission level: read-only (10).
         */
        get: operations["listDeviceTags"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/part-numbers": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * List the part numbers
         * @description Lists the distinct part numbers of the modules, with their number of modules. An aggregate: items have no id nor url. Required permission level: read-only (10).
         */
        get: operations["listPartNumbers"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/software-versions": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * List the software versions
         * @description Lists the distinct (non empty) software versions of the devices, with their number of devices. An aggregate: items have no id nor url. Required permission level: read-only (10).
         */
        get: operations["listSoftwareVersions"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/diagnostics": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * List the diagnostics
         * @description Lists the diagnostics, in their brief view by default. Required permission level: read-only (10).
         */
        get: operations["listDiagnostics"];
        put?: never;
        /**
         * Create a diagnostic
         * @description Creates a diagnostic: a CLI command (SIMPLE), or a JavaScript or Python script. Required permission level: execute-read-write (500).
         */
        post: operations["createDiagnostic"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/diagnostics/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Get a diagnostic
         * @description Gets the definition of a diagnostic (its results are listed by device). Required permission level: read-only (10).
         */
        get: operations["getDiagnostic"];
        /**
         * Replace a diagnostic
         * @description Replaces the definition of a diagnostic (its type can't change). The results of the diagnostic are deleted when its target group changes. With If-Match, the diagnostic must still be at the given revision (ETag). Required permission level: execute-read-write (500).
         */
        put: operations["replaceDiagnostic"];
        post?: never;
        /**
         * Delete a diagnostic
         * @description Deletes a diagnostic, with its results. With If-Match, the diagnostic must still be at the given revision (ETag). Required permission level: execute-read-write (500).
         */
        delete: operations["deleteDiagnostic"];
        options?: never;
        head?: never;
        /**
         * Update a diagnostic
         * @description Changes some properties of a diagnostic (JSON merge patch, RFC 7396). With If-Match, the diagnostic must still be at the given revision (ETag). Required permission level: execute-read-write (500).
         */
        patch: operations["updateDiagnostic"];
        trace?: never;
    };
    "/devices/{id}/diagnostic-results": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * List the diagnostic results of a device
         * @description Lists the last result of each diagnostic run on a device, with the diagnostic as a reference. Required permission level: read-only (10).
         */
        get: operations["listDiagnosticResults"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/domains": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * List the domains
         * @description Lists the device domains, in their brief view by default. Required permission level: read-only (10).
         */
        get: operations["listDomains"];
        put?: never;
        /**
         * Create a domain
         * @description Creates a device domain; its name must be unique. Required permission level: admin (1000).
         */
        post: operations["createDomain"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/domains/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Get a domain
         * @description Gets a device domain, with the addresses of the server in it. Required permission level: read-only (10).
         */
        get: operations["getDomain"];
        /**
         * Replace a domain
         * @description Replaces the definition of a domain. With If-Match, the domain must still be at the given revision (ETag). Required permission level: admin (1000).
         */
        put: operations["replaceDomain"];
        post?: never;
        /**
         * Delete a domain
         * @description Deletes a domain, which must not be used by any device or credential set. With If-Match, the domain must still be at the given revision (ETag). Required permission level: admin (1000).
         */
        delete: operations["deleteDomain"];
        options?: never;
        head?: never;
        /**
         * Update a domain
         * @description Changes some properties of a domain (JSON merge patch, RFC 7396). With If-Match, the domain must still be at the given revision (ETag). Required permission level: admin (1000).
         */
        patch: operations["updateDomain"];
        trace?: never;
    };
    "/groups": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * List the groups
         * @description Lists the device groups, in their brief view by default. The device filter gives the groups a device is a member of. Required permission level: read-only (10).
         */
        get: operations["listGroups"];
        put?: never;
        /**
         * Create a group
         * @description Creates a device group: a static group of the given devices, or a dynamic group of the devices matching the query. Required permission level: read-write (100).
         */
        post: operations["createGroup"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/groups/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Get a group
         * @description Gets a static or dynamic device group (its devices are listed by GET /devices?group={id}). Required permission level: read-only (10).
         */
        get: operations["getGroup"];
        /**
         * Replace a group
         * @description Replaces the definition of a group (its type can't change; the devices of a static group are unchanged unless given). With If-Match, the group must still be at the given revision (ETag). Required permission level: read-write (100).
         */
        put: operations["replaceGroup"];
        post?: never;
        /**
         * Delete a group
         * @description Deletes a group (not its devices). With If-Match, the group must still be at the given revision (ETag). Required permission level: read-write (100).
         */
        delete: operations["deleteGroup"];
        options?: never;
        head?: never;
        /**
         * Update a group
         * @description Changes some properties of a group (JSON merge patch, RFC 7396). With If-Match, the group must still be at the given revision (ETag). Required permission level: read-write (100).
         */
        patch: operations["updateGroup"];
        trace?: never;
    };
    "/groups/{id}/devices": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * List the devices of a group
         * @description Lists the devices of a group, as the device list filtered on the group (same parameters). Required permission level: read-only (10).
         */
        get: operations["listGroupDevices"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/hooks": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * List the hooks
         * @description Lists the hooks, in their brief view by default. Required permission level: admin (1000).
         */
        get: operations["listHooks"];
        put?: never;
        /**
         * Create a hook
         * @description Creates a hook: Netshot runs its action when one of its triggers occurs (a Web hook posts the event to a URL). Required permission level: admin (1000).
         */
        post: operations["createHook"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/hooks/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Get a hook
         * @description Gets a hook, with its triggers and its action. Required permission level: admin (1000).
         */
        get: operations["getHook"];
        /**
         * Replace a hook
         * @description Replaces the definition of a hook (its type can't change). With If-Match, the hook must still be at the given revision (ETag). Required permission level: admin (1000).
         */
        put: operations["replaceHook"];
        post?: never;
        /**
         * Delete a hook
         * @description Deletes a hook. With If-Match, the hook must still be at the given revision (ETag). Required permission level: admin (1000).
         */
        delete: operations["deleteHook"];
        options?: never;
        head?: never;
        /**
         * Update a hook
         * @description Changes some properties of a hook (JSON merge patch, RFC 7396; the triggers are replaced as a whole). With If-Match, the hook must still be at the given revision (ETag). Required permission level: admin (1000).
         */
        patch: operations["updateHook"];
        trace?: never;
    };
    "/scripts": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * List the scripts
         * @description Lists the command scripts, in their brief view by default (without the code). The user inputs are only extracted (by evaluating the scripts) when they are asked for. Required permission level: execute-read-write (500).
         */
        get: operations["listScripts"];
        put?: never;
        /**
         * Create a script
         * @description Validates and creates a command script, the creator being the user. Required permission level: execute-read-write (500).
         */
        post: operations["createScript"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/scripts/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Get a script
         * @description Gets a command script, with its source and the user inputs it declares. Required permission level: execute-read-write (500).
         */
        get: operations["getScript"];
        /**
         * Replace a script
         * @description Validates and replaces the definition of a command script (the creator is kept). With If-Match, the script must still be at the given revision (ETag). Required permission level: execute-read-write (500).
         */
        put: operations["replaceScript"];
        post?: never;
        /**
         * Delete a script
         * @description Deletes a command script. With If-Match, the script must still be at the given revision (ETag). Required permission level: execute-read-write (500).
         */
        delete: operations["deleteScript"];
        options?: never;
        head?: never;
        /**
         * Update a script
         * @description Changes some properties of a command script (JSON merge patch, RFC 7396), validated as on creation (the creator is kept). With If-Match, the script must still be at the given revision (ETag). Required permission level: execute-read-write (500).
         */
        patch: operations["updateScript"];
        trace?: never;
    };
    "/scripts/validate": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Validate a script
         * @description Checks the driver, the name and the code of a script definition (by evaluating it) without saving it: 200 with the script and its user inputs, 400 with the problem otherwise. Required permission level: execute-read-write (500).
         */
        post: operations["validateScript"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/health": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Probe the health of the server
         * @description Liveness and readiness probe, for load balancers and orchestrators. Not authenticated, and it gives nothing but the status (no version, no detail): 200 with status UP when all the services of the server are running and healthy, 503 with status DOWN otherwise (while starting or stopping, or when a service fails). The services are detailed by GET /system/services. No authentication is needed.
         */
        get: operations["getHealth"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/system/cluster/master": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Check whether the server is the cluster master
         * @description Gets the mastership status of the server answering, to let a load balancer send the requests to the master only. Not authenticated. Answers 200 when the server is the master (or clustering is not enabled) and 503 when it is not. No authentication is needed.
         */
        get: operations["getClusterMaster"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/system/info": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Get the server information
         * @description Gets the version of Netshot, the time of the server and the idle timeout of the user sessions. Required permission level: read-only (10).
         */
        get: operations["getSystemInfo"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/system/cluster/members": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * List the cluster members
         * @description Lists the members of the high availability cluster (none if clustering is not enabled), in a single page. Required permission level: admin (1000).
         */
        get: operations["listClusterMembers"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/system/services": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * List the services of the server
         * @description Lists the services of the server (task manager, Syslog server, web server...) in start order, with their state, whether they are healthy and their statistics, in a single page. Required permission level: admin (1000).
         */
        get: operations["listServices"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/devices/{id}/tasks": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * List the tasks of a device
         * @description Lists the tasks targeting a device, as the task list filtered on the device (same parameters). Required permission level: read-only (10).
         */
        get: operations["listDeviceTasks"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/tasks/{id}/cancel": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Cancel a task
         * @description Cancels a scheduled task, or requests the cancellation of a running group task or of a device task still waiting for its device (cancelRequested). Refused (409) in any other status. Required permission level: read-write (100).
         */
        post: operations["cancelTask"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/tasks": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * List the tasks
         * @description Lists the tasks, in their brief view by default, the latest first. Required permission level: read-only (10).
         */
        get: operations["listTasks"];
        put?: never;
        /**
         * Create a task
         * @description Creates a task and schedules it (as soon as possible by default). Answers 202 with the task, whose location is in the Location header. Running scripts needs the execute-read-write role, scanning subnets the read-write role, and purging the database the admin role. Required permission level: operator (50).
         */
        post: operations["createTask"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/tasks/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Get a task
         * @description Gets a task, with its state, schedule, parameters and log (the debug log is apart). Required permission level: read-only (10).
         */
        get: operations["getTask"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/tasks/{id}/debug-log": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Get the debug log of a task
         * @description Gets the full debug log of a task run with debug enabled. Required permission level: read-write (100).
         */
        get: operations["getTaskDebugLog"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/tasks/stats": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Count the tasks
         * @description Counts the tasks matching the filters of the task list, by the values of up to two fields (groupBy) and/or by time bucket (interval, on executionDate by default). Without execution date, a task isn't counted by executionDate. Required permission level: read-only (10).
         */
        get: operations["getTaskStats"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/users": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * List the users
         * @description Lists the Netshot users, in their brief view by default. Required permission level: admin (1000).
         */
        get: operations["listUsers"];
        put?: never;
        /**
         * Create a user
         * @description Creates a local user (the password is required, and must comply with the password policy) or a remote one (no password: it authenticates through RADIUS, TACACS+ or OIDC, and the user only gives it its permission level). Required permission level: admin (1000).
         */
        post: operations["createUser"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/users/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Get a user
         * @description Gets a user (never its password). Required permission level: admin (1000).
         */
        get: operations["getUser"];
        /**
         * Replace a user
         * @description Replaces the definition of a user. An absent password is unchanged (it is required to make a remote user a local one). A user can't edit itself (403). With If-Match, the user must still be at the given revision (ETag). Required permission level: admin (1000).
         */
        put: operations["replaceUser"];
        post?: never;
        /**
         * Delete a user
         * @description Deletes a user. A user can't delete itself (403). With If-Match, the user must still be at the given revision (ETag). Required permission level: admin (1000).
         */
        delete: operations["deleteUser"];
        options?: never;
        head?: never;
        /**
         * Update a user
         * @description Changes some properties of a user (JSON merge patch, RFC 7396). The password is changed by giving one. A user can't edit itself (403). With If-Match, the user must still be at the given revision (ETag). Required permission level: admin (1000).
         */
        patch: operations["updateUser"];
        trace?: never;
    };
    "/vault-instances": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * List the Vault instances
         * @description Lists the Vault instances, in their brief view by default. The secrets are never returned. A user who is not an administrator only sees the instances allowing the non-admin use (nonAdminUse). Required permission level: read-only (10).
         */
        get: operations["listVaultInstances"];
        put?: never;
        /**
         * Create a Vault instance
         * @description Creates a Vault instance. The secrets required by the authentication method must be given. Required permission level: admin (1000).
         */
        post: operations["createVaultInstance"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/vault-instances/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Get a Vault instance
         * @description Gets a Vault instance. The secrets are never returned, only whether they are set. A user who is not an administrator only gets the instances allowing the non-admin use. Required permission level: read-only (10).
         */
        get: operations["getVaultInstance"];
        /**
         * Replace a Vault instance
         * @description Replaces the definition of a Vault instance. A secret left out is unchanged; a secret set to null is cleared (which an authentication method needing it refuses). With If-Match, the Vault instance must still be at the given revision (ETag). Required permission level: admin (1000).
         */
        put: operations["replaceVaultInstance"];
        post?: never;
        /**
         * Delete a Vault instance
         * @description Deletes a Vault instance, which must not be referenced by any credential field. With If-Match, the Vault instance must still be at the given revision (ETag). Required permission level: admin (1000).
         */
        delete: operations["deleteVaultInstance"];
        options?: never;
        head?: never;
        /**
         * Update a Vault instance
         * @description Changes some properties of a Vault instance (JSON merge patch, RFC 7396). The secrets are unchanged unless the patch gives them. With If-Match, the Vault instance must still be at the given revision (ETag). Required permission level: admin (1000).
         */
        patch: operations["updateVaultInstance"];
        trace?: never;
    };
    "/vault-instances/{id}/test": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Test a Vault instance
         * @description Tries to log in to a saved Vault instance, without changing anything. A failed login is a successful answer with success=false and the reason. Required permission level: admin (1000).
         */
        post: operations["testVaultInstance"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/vault-instances/test": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Test a Vault instance definition
         * @description Tries to log in with a Vault instance definition which isn't saved (it must be complete, secrets included). A failed login is a successful answer with success=false and the reason. Required permission level: admin (1000).
         */
        post: operations["testVaultInstanceDefinition"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
}
export type webhooks = Record<string, never>;
export interface components {
    schemas: {
        /** @description API token (the value of the token is not part of it) */
        ApiToken: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The path of the API token */
            url: string;
            /** @description The description (or a name made of the ID if there is none) */
            display: string;
            /**
             * Format: date-time
             * @description The date of the creation of the token
             */
            creationDate: Date | null;
            /**
             * Format: date-time
             * @description The date from which the token isn't accepted anymore (null: it never expires)
             */
            expirationDate: Date | null;
            /** @description The description */
            description: string;
            /**
             * Format: int32
             * @description The permission level (10 read-only, 50 operator, 100 read-write, 500 execute-read-write, 1000 admin)
             */
            level: number;
            /** @description The name of the highest role the level gives */
            role: string | null;
        };
        /** @description Brief view of ApiToken (the default view of the lists, and the form of a reference) */
        ApiTokenBrief: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The path of the API token */
            url: string;
            /** @description The description (or a name made of the ID if there is none) */
            display: string;
            /**
             * Format: date-time
             * @description The date from which the token isn't accepted anymore (null: it never expires)
             */
            expirationDate: Date | null;
            /** @description The description */
            description: string;
            /**
             * Format: int32
             * @description The permission level (10 read-only, 50 operator, 100 read-write, 500 execute-read-write, 1000 admin)
             */
            level: number;
        };
        /** @description A newly created API token, with its value (only given once) */
        ApiTokenCreated: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The path of the API token */
            url: string;
            /** @description The description (or a name made of the ID if there is none) */
            display: string;
            /**
             * Format: date-time
             * @description The date of the creation of the token
             */
            creationDate: Date | null;
            /**
             * Format: date-time
             * @description The date from which the token isn't accepted anymore (null: it never expires)
             */
            expirationDate: Date | null;
            /** @description The description */
            description: string;
            /**
             * Format: int32
             * @description The permission level (10 read-only, 50 operator, 100 read-write, 500 execute-read-write, 1000 admin)
             */
            level: number;
            /** @description The name of the highest role the level gives */
            role: string | null;
            /**
             * Format: password
             * @description The token value (32 alphanumeric characters), to send in the X-Netshot-API-Token header
             */
            token: string;
        };
        /** @description Definition of an API token */
        ApiTokenRequest: {
            /** @description The description (null: empty) */
            description?: string | null;
            /**
             * Format: int32
             * @description The permission level (10 read-only, 50 operator, 100 read-write, 500 execute-read-write, 1000 admin)
             */
            level: number;
            /**
             * Format: date-time
             * @description The date from which the token isn't accepted anymore, in the future (null: it never expires)
             */
            expirationDate?: Date | null;
            /** @description The token value to register (32 alphanumeric characters), if it isn't to be generated: only given at creation, and never returned afterwards */
            token?: string | null;
        };
        /**
         * @description What a driver attribute describes:
         *     - `DEVICE`: the device (one current value)
         *     - `CONFIG`: each configuration
         * @enum {string}
         */
        AttributeLevel: "DEVICE" | "CONFIG";
        /**
         * @description Type of an attribute:
         *     - `TEXT`: short text
         *     - `LONGTEXT`: long text (downloaded apart for a configuration)
         *     - `NUMERIC`: number
         *     - `BINARY`: true or false
         *     - `BINARYFILE`: file (downloaded apart)
         *     - `DATE`: date
         *     - `ENUM`: one of a list of values
         * @enum {string}
         */
        AttributeType: "NUMERIC" | "TEXT" | "LONGTEXT" | "DATE" | "BINARY" | "BINARYFILE" | "ENUM";
        /** @description Mastership status of the server in the high availability cluster */
        ClusterMaster: {
            /** @description Whether clustering is enabled */
            clusterEnabled: boolean;
            /** @description Whether the server is the master (true if clustering is not enabled) */
            master: boolean;
            /** @description The instance ID of the current master, if any */
            currentMasterId: string | null;
        };
        /** @description Member of the high availability cluster */
        ClusterMember: {
            /** @description The unique ID of the instance */
            instanceId: string;
            /** @description The host name of the member */
            display: string;
            /** @description Whether the member is the server answering */
            local: boolean;
            /** @description The host name */
            hostname: string | null;
            /**
             * Format: int32
             * @description The version of the clustering protocol
             */
            clusteringVersion: number;
            /**
             * Format: int32
             * @description The priority to become the master (the higher the better)
             */
            masterPriority: number;
            /**
             * Format: int32
             * @description The priority to run tasks
             */
            runnerPriority: number;
            /**
             * Format: int32
             * @description The weight of the member when tasks are distributed
             */
            runnerWeight: number;
            /** @description The version of Netshot */
            appVersion: string | null;
            /** @description The version of the JVM */
            jvmVersion: string | null;
            /** @description The hash of the loaded drivers */
            driverHash: string | null;
            /** @description The mastership status (MEMBER, MASTER, EXPIRED or NEGOTIATING) */
            status: components["schemas"]["ClusterMemberStatus"] | null;
            /**
             * Format: date-time
             * @description When the status last changed
             */
            lastStatusChangeDate: Date | null;
            /**
             * Format: date-time
             * @description When the member was last seen
             */
            lastSeenDate: Date | null;
        };
        /**
         * @description Status of a cluster member:
         *     - `MASTER`: the master: it assigns the tasks
         *     - `MEMBER`: an active member, not the master
         *     - `NEGOTIATING`: starting: the master is being chosen
         *     - `EXPIRED`: not seen for a while
         * @enum {string}
         */
        ClusterMemberStatus: "MEMBER" | "MASTER" | "EXPIRED" | "NEGOTIATING";
        /** @description Options of a compliance check of a device */
        ComplianceCheckRequest: {
            /** @description The comments of the task */
            comments?: string | null;
            /**
             * @description The type of schedule
             * @default ASAP
             */
            scheduleType?: components["schemas"]["TaskScheduleType"] | null;
            /**
             * Format: date-time
             * @description The reference date of the schedule: when to run the task (AT, required, at least one minute from now), or when its recurrence starts
             */
            scheduleReference?: Date | null;
            /**
             * Format: int32
             * @description The factor of the recurrence (2 with DAILY: every other day)
             * @default 1
             */
            scheduleFactor?: number | null;
            /**
             * Format: int32
             * @description The priority, from 1 to 9 (more is better)
             * @default 5
             */
            priority?: number | null;
            /**
             * @description Whether to record a debug log of the execution
             * @default false
             */
            debugEnabled?: boolean | null;
        };
        /**
         * @description Result of the check of a rule on a device:
         *     - `CONFORMING`: the device conforms to the rule
         *     - `NONCONFORMING`: the device does not conform to the rule
         *     - `NOTAPPLICABLE`: the rule does not apply to the device
         *     - `EXEMPTED`: the device is exempted from the rule
         *     - `DISABLED`: the rule is disabled
         *     - `INVALIDRULE`: the rule is invalid, or its evaluation failed
         * @enum {string}
         */
        ComplianceResultValue: "CONFORMING" | "EXEMPTED" | "INVALIDRULE" | "DISABLED" | "NONCONFORMING" | "NOTAPPLICABLE";
        /** @description Device configuration */
        Config: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The path of the configuration */
            url: string;
            /** @description The display name (the ID and the date) */
            display: string;
            /** @description The device */
            device: components["schemas"]["DeviceBrief"];
            /**
             * Format: date-time
             * @description When the configuration was gathered
             */
            changeDate: Date;
            /** @description The author of the last change of the configuration, as reported by the device */
            author: string | null;
            /** @description The hash set by the driver to tell whether the configuration has changed, if any */
            customHash: string | null;
            /** @description The attributes (by name) */
            attributes: components["schemas"]["ConfigAttribute"][];
        };
        /** @description Attribute of a configuration */
        ConfigAttribute: {
            /** @description The type */
            type: string;
        } & (components["schemas"]["ConfigNumericAttribute"] | components["schemas"]["ConfigTextAttribute"] | components["schemas"]["ConfigLongTextAttribute"] | components["schemas"]["ConfigBinaryAttribute"] | components["schemas"]["ConfigBinaryFileAttribute"]);
        /** @description Binary (true/false) attribute of a configuration */
        ConfigBinaryAttribute: {
            /**
             * @description The type (enum property replaced by openapi-typescript)
             * @enum {string}
             */
            type: "BINARY";
            /** @description The name */
            name: string;
            /** @description The value */
            value: boolean | null;
        };
        /** @description File attribute of a configuration (downloaded apart) */
        ConfigBinaryFileAttribute: {
            /**
             * @description The type (enum property replaced by openapi-typescript)
             * @enum {string}
             */
            type: "BINARYFILE";
            /** @description The name */
            name: string;
            /** @description The original name of the file */
            originalName: string | null;
            /**
             * Format: int64
             * @description The size of the file, in bytes
             */
            fileSize: number;
            /** @description The checksum of the file (sha256:) */
            checksum: string | null;
            /** @description The path to download the file */
            url: string;
        };
        /** @description Brief view of Config (the default view of the lists, and the form of a reference) */
        ConfigBrief: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The path of the configuration */
            url: string;
            /** @description The display name (the ID and the date) */
            display: string;
            /** @description The device */
            device: components["schemas"]["DeviceBrief"];
            /**
             * Format: date-time
             * @description When the configuration was gathered
             */
            changeDate: Date;
            /** @description The author of the last change of the configuration, as reported by the device */
            author: string | null;
        };
        /** @description Difference between two configurations, in an item */
        ConfigDelta: {
            /** @description The type of difference */
            type: components["schemas"]["ConfigDeltaType"];
            /**
             * Format: int32
             * @description The position (line index) of the difference in the original lines
             */
            originalPosition: number;
            /**
             * Format: int32
             * @description The position (line index) of the difference in the revised lines
             */
            revisedPosition: number;
            /** @description The original lines */
            originalLines: string[];
            /** @description The revised lines */
            revisedLines: string[];
            /** @description The (up to 3) original lines before the difference */
            preContext: string[];
            /** @description The (up to 3) original lines after the difference */
            postContext: string[];
            /** @description The (indentation-based) hierarchy of the original lines the difference is in */
            hierarchy: components["schemas"]["ConfigDiffLine"][];
        };
        /**
         * @description Type of a difference between two configurations:
         *     - `CHANGE`: changed lines
         *     - `INSERT`: added lines
         *     - `DELETE`: removed lines
         * @enum {string}
         */
        ConfigDeltaType: "CHANGE" | "DELETE" | "INSERT";
        /** @description Differences between two configurations */
        ConfigDiff: {
            /** @description The original configuration (null for the empty configuration standing for "no previous configuration") */
            original: components["schemas"]["ConfigBrief"] | null;
            /** @description The revised configuration */
            revised: components["schemas"]["ConfigBrief"] | null;
            /**
             * Format: date-time
             * @description The change date of the original configuration
             */
            originalDate: Date | null;
            /**
             * Format: date-time
             * @description The change date of the revised configuration
             */
            revisedDate: Date | null;
            /** @description The differences, by title of the compared item of the driver (none for an item which didn't change) */
            deltas: {
                [key: string]: components["schemas"]["ConfigDelta"][];
            };
        };
        /**
         * @description The references of a representation which can be expanded (dotted paths for the nested ones)
         * @enum {string}
         */
        ConfigDiffExpand: "original" | "original.device" | "original.device.mgmtDomain" | "original.device.driver" | "original.device.accesses.globalCredentialSet" | "original.device.accesses.globalCredentialSet.mgmtDomain" | "original.device.accesses.globalCredentialSet.usernameVault.vaultInstance" | "original.device.accesses.globalCredentialSet.passwordVault.vaultInstance" | "original.device.accesses.globalCredentialSet.superPasswordVault.vaultInstance" | "original.device.accesses.globalCredentialSet.privateKeyVault.vaultInstance" | "original.device.accesses.globalCredentialSet.communityVault.vaultInstance" | "original.device.accesses.globalCredentialSet.authKeyVault.vaultInstance" | "original.device.accesses.globalCredentialSet.privKeyVault.vaultInstance" | "original.device.accesses.specificCredentialSet.mgmtDomain" | "original.device.accesses.specificCredentialSet.usernameVault.vaultInstance" | "original.device.accesses.specificCredentialSet.passwordVault.vaultInstance" | "original.device.accesses.specificCredentialSet.superPasswordVault.vaultInstance" | "original.device.accesses.specificCredentialSet.privateKeyVault.vaultInstance" | "original.device.accesses.specificCredentialSet.communityVault.vaultInstance" | "original.device.accesses.specificCredentialSet.authKeyVault.vaultInstance" | "original.device.accesses.specificCredentialSet.privKeyVault.vaultInstance" | "original.device.ownerGroups" | "revised" | "revised.device" | "revised.device.mgmtDomain" | "revised.device.driver" | "revised.device.accesses.globalCredentialSet" | "revised.device.accesses.globalCredentialSet.mgmtDomain" | "revised.device.accesses.globalCredentialSet.usernameVault.vaultInstance" | "revised.device.accesses.globalCredentialSet.passwordVault.vaultInstance" | "revised.device.accesses.globalCredentialSet.superPasswordVault.vaultInstance" | "revised.device.accesses.globalCredentialSet.privateKeyVault.vaultInstance" | "revised.device.accesses.globalCredentialSet.communityVault.vaultInstance" | "revised.device.accesses.globalCredentialSet.authKeyVault.vaultInstance" | "revised.device.accesses.globalCredentialSet.privKeyVault.vaultInstance" | "revised.device.accesses.specificCredentialSet.mgmtDomain" | "revised.device.accesses.specificCredentialSet.usernameVault.vaultInstance" | "revised.device.accesses.specificCredentialSet.passwordVault.vaultInstance" | "revised.device.accesses.specificCredentialSet.superPasswordVault.vaultInstance" | "revised.device.accesses.specificCredentialSet.privateKeyVault.vaultInstance" | "revised.device.accesses.specificCredentialSet.communityVault.vaultInstance" | "revised.device.accesses.specificCredentialSet.authKeyVault.vaultInstance" | "revised.device.accesses.specificCredentialSet.privKeyVault.vaultInstance" | "revised.device.ownerGroups";
        /** @description Line of a configuration, with its position */
        ConfigDiffLine: {
            /** @description The line */
            line: string;
            /**
             * Format: int32
             * @description The position
             */
            position: number;
        };
        /**
         * @description The references of a representation which can be expanded (dotted paths for the nested ones)
         * @enum {string}
         */
        ConfigExpand: "device" | "device.mgmtDomain" | "device.driver" | "device.accesses.globalCredentialSet" | "device.accesses.globalCredentialSet.mgmtDomain" | "device.accesses.globalCredentialSet.usernameVault.vaultInstance" | "device.accesses.globalCredentialSet.passwordVault.vaultInstance" | "device.accesses.globalCredentialSet.superPasswordVault.vaultInstance" | "device.accesses.globalCredentialSet.privateKeyVault.vaultInstance" | "device.accesses.globalCredentialSet.communityVault.vaultInstance" | "device.accesses.globalCredentialSet.authKeyVault.vaultInstance" | "device.accesses.globalCredentialSet.privKeyVault.vaultInstance" | "device.accesses.specificCredentialSet.mgmtDomain" | "device.accesses.specificCredentialSet.usernameVault.vaultInstance" | "device.accesses.specificCredentialSet.passwordVault.vaultInstance" | "device.accesses.specificCredentialSet.superPasswordVault.vaultInstance" | "device.accesses.specificCredentialSet.privateKeyVault.vaultInstance" | "device.accesses.specificCredentialSet.communityVault.vaultInstance" | "device.accesses.specificCredentialSet.authKeyVault.vaultInstance" | "device.accesses.specificCredentialSet.privKeyVault.vaultInstance" | "device.ownerGroups";
        /** @description Long text attribute of a configuration (downloaded apart) */
        ConfigLongTextAttribute: {
            /**
             * @description The type (enum property replaced by openapi-typescript)
             * @enum {string}
             */
            type: "LONGTEXT";
            /** @description The name */
            name: string;
            /** @description The path to download the text */
            url: string;
        };
        /** @description Numeric attribute of a configuration */
        ConfigNumericAttribute: {
            /**
             * @description The type (enum property replaced by openapi-typescript)
             * @enum {string}
             */
            type: "NUMERIC";
            /** @description The name */
            name: string;
            /**
             * Format: double
             * @description The value
             */
            value: number | null;
        };
        /** @description Text attribute of a configuration */
        ConfigTextAttribute: {
            /**
             * @description The type (enum property replaced by openapi-typescript)
             * @enum {string}
             */
            type: "TEXT";
            /** @description The name */
            name: string;
            /** @description The value */
            value: string | null;
        };
        /**
         * @description Level of a software version, given by the software rules:
         *     - `GOLD`: gold
         *     - `SILVER`: silver
         *     - `BRONZE`: bronze
         *     - `UNKNOWN`: no rule matches the device
         * @enum {string}
         */
        ConformanceLevel: "GOLD" | "SILVER" | "BRONZE" | "UNKNOWN";
        /** @description Device credential set (secrets are never returned) */
        CredentialSet: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The path of the credential set (null for a set specific to a device) */
            url: string | null;
            /** @description The display name */
            display: string;
            /**
             * Format: int64
             * @description The revision, incremented on each change (the ETag)
             */
            revision: number;
            /**
             * Format: date-time
             * @description The date of the last change
             */
            changeDate: Date | null;
            /** @description The name */
            name: string;
            /** @description The type (SSH, SSH_KEY, TELNET, HTTP, SNMP_V1, SNMP_V2C, SNMP_V3) */
            type: components["schemas"]["CredentialSetType"];
            /** @description The domain the set is restricted to (null for all) */
            mgmtDomain: components["schemas"]["DomainBrief"] | null;
            /** @description Whether the set is specific to a device access */
            deviceSpecific: boolean;
            /** @description The local user name (CLI, HTTP and SNMPv3 sets; null if read from a Vault instance) */
            username: string | null;
            /** @description Where the user name is read from, if it is Vault-backed */
            usernameVault: components["schemas"]["VaultSecret"] | null;
            /** @description Whether a password is set (SSH, Telnet, HTTP; the passphrase of the key for SSH_KEY) */
            hasPassword: boolean | null;
            /** @description Where the password is read from, if it is Vault-backed */
            passwordVault: components["schemas"]["VaultSecret"] | null;
            /** @description Whether a super (enable) password is set (SSH, SSH_KEY, Telnet) */
            hasSuperPassword: boolean | null;
            /** @description Where the super password is read from, if it is Vault-backed */
            superPasswordVault: components["schemas"]["VaultSecret"] | null;
            /** @description Whether a private key is set (SSH_KEY) */
            hasPrivateKey: boolean | null;
            /** @description Where the private key is read from, if it is Vault-backed */
            privateKeyVault: components["schemas"]["VaultSecret"] | null;
            /** @description Whether a community is set (SNMP_V1, SNMP_V2C) */
            hasCommunity: boolean | null;
            /** @description Where the community is read from, if it is Vault-backed */
            communityVault: components["schemas"]["VaultSecret"] | null;
            /** @description The SNMPv3 authentication protocol */
            authType: components["schemas"]["SnmpV3AuthProtocol"] | null;
            /** @description Whether an SNMPv3 authentication key is set */
            hasAuthKey: boolean | null;
            /** @description Where the authentication key is read from, if it is Vault-backed */
            authKeyVault: components["schemas"]["VaultSecret"] | null;
            /** @description The SNMPv3 privacy protocol */
            privType: components["schemas"]["SnmpV3PrivProtocol"] | null;
            /** @description Whether an SNMPv3 privacy key is set */
            hasPrivKey: boolean | null;
            /** @description Where the privacy key is read from, if it is Vault-backed */
            privKeyVault: components["schemas"]["VaultSecret"] | null;
        };
        /** @description Brief view of CredentialSet (the default view of the lists, and the form of a reference) */
        CredentialSetBrief: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The path of the credential set (null for a set specific to a device) */
            url: string | null;
            /** @description The display name */
            display: string;
            /** @description The name */
            name: string;
            /** @description The type (SSH, SSH_KEY, TELNET, HTTP, SNMP_V1, SNMP_V2C, SNMP_V3) */
            type: components["schemas"]["CredentialSetType"];
        };
        /**
         * @description The references of a representation which can be expanded (dotted paths for the nested ones)
         * @enum {string}
         */
        CredentialSetExpand: "mgmtDomain" | "usernameVault.vaultInstance" | "passwordVault.vaultInstance" | "superPasswordVault.vaultInstance" | "privateKeyVault.vaultInstance" | "communityVault.vaultInstance" | "authKeyVault.vaultInstance" | "privKeyVault.vaultInstance";
        /** @description JSON merge patch (RFC 7396) of CredentialSetRequest: the properties to change only; null clears an optional one, a list is replaced as a whole */
        CredentialSetPatch: {
            /** @description The name */
            name?: string;
            /** @description The type (it can't change) */
            type?: components["schemas"]["CredentialSetType"];
            /** @description The domain the credential set is restricted to (its ID, or an object with its ID); null: none */
            mgmtDomain?: components["schemas"]["RefId"] | null;
            /** @description The user name (SSH, SSH_KEY, TELNET, HTTP, SNMP_V3) */
            username?: string | null;
            /** @description Where to read the user name from */
            usernameVault?: components["schemas"]["VaultSecretRequest"] | null;
            /**
             * Format: password
             * @description Write-only secret: absent leaves the stored value unchanged, null clears it
             */
            password?: string | null;
            /** @description Where to read the password from */
            passwordVault?: components["schemas"]["VaultSecretRequest"] | null;
            /**
             * Format: password
             * @description Write-only secret: absent leaves the stored value unchanged, null clears it
             */
            superPassword?: string | null;
            /** @description Where to read the super password from */
            superPasswordVault?: components["schemas"]["VaultSecretRequest"] | null;
            /**
             * Format: password
             * @description Write-only secret: absent leaves the stored value unchanged, null clears it
             */
            privateKey?: string | null;
            /** @description Where to read the private key from */
            privateKeyVault?: components["schemas"]["VaultSecretRequest"] | null;
            /**
             * Format: password
             * @description Write-only secret: absent leaves the stored value unchanged, null clears it
             */
            community?: string | null;
            /** @description Where to read the community from */
            communityVault?: components["schemas"]["VaultSecretRequest"] | null;
            /** @description The authentication protocol (SNMP_V3) */
            authType?: components["schemas"]["SnmpV3AuthProtocol"] | null;
            /**
             * Format: password
             * @description Write-only secret: absent leaves the stored value unchanged, null clears it
             */
            authKey?: string | null;
            /** @description Where to read the authentication key from */
            authKeyVault?: components["schemas"]["VaultSecretRequest"] | null;
            /** @description The privacy protocol (SNMP_V3) */
            privType?: components["schemas"]["SnmpV3PrivProtocol"] | null;
            /**
             * Format: password
             * @description Write-only secret: absent leaves the stored value unchanged, null clears it
             */
            privKey?: string | null;
            /** @description Where to read the privacy key from */
            privKeyVault?: components["schemas"]["VaultSecretRequest"] | null;
        };
        /** @description Definition of a global credential set */
        CredentialSetRequest: {
            /** @description The name */
            name: string;
            /** @description The type (it can't change) */
            type: components["schemas"]["CredentialSetType"];
            /** @description The domain the credential set is restricted to (its ID, or an object with its ID); null: none */
            mgmtDomain?: components["schemas"]["RefId"] | null;
            /** @description The user name (SSH, SSH_KEY, TELNET, HTTP, SNMP_V3) */
            username?: string | null;
            /** @description Where to read the user name from */
            usernameVault?: components["schemas"]["VaultSecretRequest"] | null;
            /**
             * Format: password
             * @description Write-only secret: absent leaves the stored value unchanged, null clears it
             */
            password?: string | null;
            /** @description Where to read the password from */
            passwordVault?: components["schemas"]["VaultSecretRequest"] | null;
            /**
             * Format: password
             * @description Write-only secret: absent leaves the stored value unchanged, null clears it
             */
            superPassword?: string | null;
            /** @description Where to read the super password from */
            superPasswordVault?: components["schemas"]["VaultSecretRequest"] | null;
            /**
             * Format: password
             * @description Write-only secret: absent leaves the stored value unchanged, null clears it
             */
            privateKey?: string | null;
            /** @description Where to read the private key from */
            privateKeyVault?: components["schemas"]["VaultSecretRequest"] | null;
            /**
             * Format: password
             * @description Write-only secret: absent leaves the stored value unchanged, null clears it
             */
            community?: string | null;
            /** @description Where to read the community from */
            communityVault?: components["schemas"]["VaultSecretRequest"] | null;
            /**
             * @description The authentication protocol (SNMP_V3)
             * @default NONE
             */
            authType?: components["schemas"]["SnmpV3AuthProtocol"] | null;
            /**
             * Format: password
             * @description Write-only secret: absent leaves the stored value unchanged, null clears it
             */
            authKey?: string | null;
            /** @description Where to read the authentication key from */
            authKeyVault?: components["schemas"]["VaultSecretRequest"] | null;
            /**
             * @description The privacy protocol (SNMP_V3)
             * @default NONE
             */
            privType?: components["schemas"]["SnmpV3PrivProtocol"] | null;
            /**
             * Format: password
             * @description Write-only secret: absent leaves the stored value unchanged, null clears it
             */
            privKey?: string | null;
            /** @description Where to read the privacy key from */
            privKeyVault?: components["schemas"]["VaultSecretRequest"] | null;
        };
        /**
         * @description Type of credential set:
         *     - `SSH`: SSH user name and password
         *     - `SSH_KEY`: SSH user name and private key
         *     - `TELNET`: Telnet user name and password
         *     - `HTTP`: HTTP(S) user name and password
         *     - `SNMP_V1`: SNMP v1 community
         *     - `SNMP_V2C`: SNMP v2c community
         *     - `SNMP_V3`: SNMP v3 user
         * @enum {string}
         */
        CredentialSetType: "SSH" | "SSH_KEY" | "TELNET" | "HTTP" | "SNMP_V1" | "SNMP_V2C" | "SNMP_V3";
        /** @description The principal (user or API token) a request is authenticated as */
        CurrentUser: {
            /**
             * Format: int64
             * @description The ID of the user or of the API token (0 for a remote user who isn't registered in Netshot)
             */
            id: number;
            /** @description The path of the user or of the API token (null if there is none) */
            url: string | null;
            /** @description The display name (the user name, or the description of the API token) */
            display: string;
            /**
             * @description USER or API_TOKEN
             * @enum {string}
             */
            kind: "USER" | "API_TOKEN";
            /**
             * @description How the request was authenticated: SESSION, JWT or API_TOKEN
             * @enum {string}
             */
            authMethod: "SESSION" | "JWT" | "API_TOKEN";
            /** @description The user name (null for an API token) */
            username: string | null;
            /** @description Whether the user is a Netshot local user, authenticated by its password (null for an API token) */
            local: boolean | null;
            /**
             * Format: int32
             * @description The permission level (10 read-only, 50 operator, 100 read-write, 500 execute-read-write, 1000 admin)
             */
            level: number;
            /** @description The name of the highest role the level gives (null if the level is below the lowest one) */
            role: string | null;
        };
        /** @description Device (network or security equipment) */
        Device: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The path of the device */
            url: string;
            /** @description The display name */
            display: string;
            /**
             * Format: int64
             * @description The revision, incremented on each change (the ETag)
             */
            revision: number;
            /**
             * Format: date-time
             * @description The date of the last change
             */
            changeDate: Date | null;
            /**
             * Format: date-time
             * @description The creation date
             */
            creationDate: Date | null;
            /** @description The user who added the device */
            creator: string | null;
            /** @description The name */
            name: string;
            /** @description The management address (IP address or host name) */
            mgmtAddress: string;
            /** @description The status */
            status: components["schemas"]["DeviceStatus"];
            /** @description The management domain */
            mgmtDomain: components["schemas"]["DomainBrief"];
            /** @description The family (model range) */
            family: string | null;
            /** @description The driver (with its name only if it isn't loaded) */
            driver: components["schemas"]["DeviceDriverBrief"] | null;
            /** @description The network class */
            networkClass: components["schemas"]["DeviceNetworkClass"] | null;
            /** @description The software version */
            softwareVersion: string | null;
            /** @description The software compliance level */
            softwareLevel: components["schemas"]["ConformanceLevel"] | null;
            /** @description The serial number */
            serialNumber: string | null;
            /** @description The location */
            location: string | null;
            /** @description The contact */
            contact: string | null;
            /** @description The comments */
            comments: string | null;
            /** @description The IP address the management address last resolved to */
            cachedIpAddress: string | null;
            /** @description Whether the device has no non-conforming configuration compliance result */
            compliant: boolean | null;
            /** @description Whether the device is past its end of life date */
            endOfLife: boolean;
            /** @description Whether the device is past its end of sale date */
            endOfSale: boolean;
            /**
             * Format: date
             * @description The end of life date
             */
            eolDate: string | null;
            /** @description The module responsible for the end of life */
            eolModule: components["schemas"]["DeviceModule"] | null;
            /**
             * Format: date
             * @description The end of sale date
             */
            eosDate: string | null;
            /** @description The module responsible for the end of sale */
            eosModule: components["schemas"]["DeviceModule"] | null;
            /**
             * Format: date-time
             * @description When the last snapshot succeeded (null if never)
             */
            lastSnapshotSuccessDate: Date | null;
            /**
             * Format: date-time
             * @description When the last snapshot failed (null if never)
             */
            lastSnapshotFailureDate: Date | null;
            /** @description The tags */
            tags: string[];
            /** @description The names of the virtual devices */
            virtualDevices: string[];
            /** @description The names of the VRF instances */
            vrfInstances: string[];
            /** @description The values of the driver options */
            options: {
                [key: string]: unknown;
            };
            /** @description The attributes collected by the driver */
            attributes: components["schemas"]["DeviceAttribute"][];
            /** @description The per-access settings */
            accesses: components["schemas"]["DeviceAccess"][];
            /** @description The groups the device belongs to */
            ownerGroups: components["schemas"]["GroupBrief"][];
        };
        /** @description Per-access settings of a device */
        DeviceAccess: {
            /** @description The name of the access, as defined by the driver */
            accessName: string;
            /** @description The address to connect to (the management address if null) */
            address: string | null;
            /**
             * Format: int32
             * @description The port (the default one if null)
             */
            port: number | null;
            /** @description The global credential set to use */
            globalCredentialSet: components["schemas"]["CredentialSetBrief"] | null;
            /** @description The credential set specific to this device access (without its secrets) */
            specificCredentialSet: components["schemas"]["CredentialSet"] | null;
            /** @description How the SSH host keys are verified */
            sshHostKeyVerification: components["schemas"]["SshHostKeyVerification"];
            /** @description The trusted SSH host keys */
            sshTrustedHostKeys: string | null;
            /**
             * Format: date-time
             * @description When the SSH host keys were trusted
             */
            sshTrustedHostKeysSince: Date | null;
            /** @description How the HTTPS certificates are verified */
            httpsCaTrustMode: components["schemas"]["HttpsCaTrustMode"];
            /** @description The custom CA certificate */
            httpsCustomCaCertificate: string | null;
        };
        /** @description Settings of one access of a device */
        DeviceAccessRequest: {
            /** @description The name of the access, as the driver declares it (such as ssh or snmp) */
            accessName: string;
            /** @description The address to use for this access instead of the management address */
            address?: string | null;
            /**
             * Format: int32
             * @description The port to use instead of the default one
             */
            port?: number | null;
            /** @description The global credential set to use, instead of trying the ones of the domain */
            globalCredentialSet?: components["schemas"]["RefId"] | null;
            /** @description The credential set specific to the device, instead of a global one */
            specificCredentialSet?: components["schemas"]["DeviceCredentialSetRequest"] | null;
            /**
             * @description How to verify the SSH host key
             * @default TRUST_ANY
             */
            sshHostKeyVerification?: components["schemas"]["SshHostKeyVerification"] | null;
            /** @description The trusted SSH host keys (one per line) */
            sshTrustedHostKeys?: string | null;
            /**
             * @description How to verify the HTTPS server certificate
             * @default SYSTEM_TRUSTSTORE
             */
            httpsCaTrustMode?: components["schemas"]["HttpsCaTrustMode"] | null;
            /** @description The CA certificate to trust, with the CUSTOM_CA mode */
            httpsCustomCaCertificate?: string | null;
        };
        /** @description Device attribute collected by the driver */
        DeviceAttribute: {
            /** @description The name of the attribute (as defined by the driver) */
            name: string;
            /** @description TEXT, LONGTEXT, NUMERIC or BINARY */
            type: components["schemas"]["DeviceAttributeType"];
            /** @description The value (a string, a number or a boolean) */
            value: (string | number | boolean) | null;
        };
        /**
         * @description Type of an attribute of a device:
         *     - `TEXT`: short text
         *     - `LONGTEXT`: long text
         *     - `NUMERIC`: number
         *     - `BINARY`: true or false
         * @enum {string}
         */
        DeviceAttributeType: "TEXT" | "LONGTEXT" | "NUMERIC" | "BINARY";
        /** @description Brief view of Device (the default view of the lists, and the form of a reference) */
        DeviceBrief: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The path of the device */
            url: string;
            /** @description The display name */
            display: string;
            /** @description The name */
            name: string;
            /** @description The management address (IP address or host name) */
            mgmtAddress: string;
            /** @description The status */
            status: components["schemas"]["DeviceStatus"];
            /** @description The family (model range) */
            family: string | null;
            /** @description The driver (with its name only if it isn't loaded) */
            driver: components["schemas"]["DeviceDriverBrief"] | null;
            /** @description The network class */
            networkClass: components["schemas"]["DeviceNetworkClass"] | null;
        };
        /** @description Compliance state of a device for a rule */
        DeviceComplianceResult: {
            /** @description The device */
            device: components["schemas"]["DeviceBrief"];
            /** @description The rule */
            rule: components["schemas"]["RuleBrief"] | null;
            /** @description The policy of the rule */
            policy: components["schemas"]["PolicyBrief"] | null;
            /** @description The result of the last check, or null if the device has not been checked */
            result: components["schemas"]["ComplianceResultValue"] | null;
            /** @description The comment of the last check */
            comment: string | null;
            /**
             * Format: date-time
             * @description The date of the last check
             */
            checkDate: Date | null;
            /**
             * Format: date-time
             * @description When the exemption of the device from the rule ends, or null if it isn't exempted
             */
            exemptionExpirationDate: Date | null;
        };
        /** @description Brief view of DeviceComplianceResult (the default view of the lists, and the form of a reference) */
        DeviceComplianceResultBrief: {
            /** @description The device */
            device: components["schemas"]["DeviceBrief"];
            /** @description The rule */
            rule: components["schemas"]["RuleBrief"] | null;
            /** @description The policy of the rule */
            policy: components["schemas"]["PolicyBrief"] | null;
            /** @description The result of the last check, or null if the device has not been checked */
            result: components["schemas"]["ComplianceResultValue"] | null;
            /**
             * Format: date-time
             * @description The date of the last check
             */
            checkDate: Date | null;
        };
        /**
         * @description The references of a representation which can be expanded (dotted paths for the nested ones)
         * @enum {string}
         */
        DeviceComplianceResultExpand: "device" | "device.mgmtDomain" | "device.driver" | "device.accesses.globalCredentialSet" | "device.accesses.globalCredentialSet.mgmtDomain" | "device.accesses.globalCredentialSet.usernameVault.vaultInstance" | "device.accesses.globalCredentialSet.passwordVault.vaultInstance" | "device.accesses.globalCredentialSet.superPasswordVault.vaultInstance" | "device.accesses.globalCredentialSet.privateKeyVault.vaultInstance" | "device.accesses.globalCredentialSet.communityVault.vaultInstance" | "device.accesses.globalCredentialSet.authKeyVault.vaultInstance" | "device.accesses.globalCredentialSet.privKeyVault.vaultInstance" | "device.accesses.specificCredentialSet.mgmtDomain" | "device.accesses.specificCredentialSet.usernameVault.vaultInstance" | "device.accesses.specificCredentialSet.passwordVault.vaultInstance" | "device.accesses.specificCredentialSet.superPasswordVault.vaultInstance" | "device.accesses.specificCredentialSet.privateKeyVault.vaultInstance" | "device.accesses.specificCredentialSet.communityVault.vaultInstance" | "device.accesses.specificCredentialSet.authKeyVault.vaultInstance" | "device.accesses.specificCredentialSet.privKeyVault.vaultInstance" | "device.ownerGroups" | "rule" | "rule.policy" | "rule.policy.targetGroups" | "rule.driver" | "policy" | "policy.targetGroups";
        /** @description Device to add */
        DeviceCreationRequest: {
            /** @description The management address (IP address or host name) */
            mgmtAddress: string;
            /** @description The management domain */
            mgmtDomain: components["schemas"]["RefId"];
            /** @description Name of the device driver; if absent, the driver is auto discovered */
            driver?: components["schemas"]["DriverRef"] | null;
            /** @description The comments */
            comments?: string | null;
            /** @description The tags */
            tags?: string[] | null;
            /** @description The values of the options of the driver (with a driver only) */
            options?: {
                [key: string]: unknown;
            } | null;
            /** @description The settings of the accesses (with a driver only) */
            accesses?: components["schemas"]["DeviceAccessRequest"][] | null;
        };
        /** @description Credential set specific to one access of a device */
        DeviceCredentialSetRequest: {
            /** @description The type of credential set */
            type: components["schemas"]["CredentialSetType"];
            /** @description The user name */
            username?: string | null;
            /** @description Where to read the user name from, instead of username */
            usernameVault?: components["schemas"]["VaultSecretRequest"] | null;
            /**
             * Format: password
             * @description Write-only secret: absent leaves the stored value unchanged, null clears it
             */
            password?: string | null;
            /** @description Where to read the password from, instead of password */
            passwordVault?: components["schemas"]["VaultSecretRequest"] | null;
            /**
             * Format: password
             * @description Write-only secret: absent leaves the stored value unchanged, null clears it
             */
            superPassword?: string | null;
            /** @description Where to read the super password from */
            superPasswordVault?: components["schemas"]["VaultSecretRequest"] | null;
            /**
             * Format: password
             * @description Write-only secret: absent leaves the stored value unchanged, null clears it
             */
            privateKey?: string | null;
            /** @description Where to read the private key from */
            privateKeyVault?: components["schemas"]["VaultSecretRequest"] | null;
            /**
             * Format: password
             * @description Write-only secret: absent leaves the stored value unchanged, null clears it
             */
            community?: string | null;
            /** @description Where to read the SNMP community from */
            communityVault?: components["schemas"]["VaultSecretRequest"] | null;
            /**
             * @description The SNMP v3 authentication protocol
             * @default NONE
             */
            authType?: components["schemas"]["SnmpV3AuthProtocol"] | null;
            /**
             * Format: password
             * @description Write-only secret: absent leaves the stored value unchanged, null clears it
             */
            authKey?: string | null;
            /** @description Where to read the SNMP v3 authentication key from */
            authKeyVault?: components["schemas"]["VaultSecretRequest"] | null;
            /**
             * @description The SNMP v3 privacy protocol
             * @default NONE
             */
            privType?: components["schemas"]["SnmpV3PrivProtocol"] | null;
            /**
             * Format: password
             * @description Write-only secret: absent leaves the stored value unchanged, null clears it
             */
            privKey?: string | null;
            /** @description Where to read the SNMP v3 privacy key from */
            privKeyVault?: components["schemas"]["VaultSecretRequest"] | null;
        };
        /** @description Device driver loaded by the server */
        DeviceDriver: {
            /** @description The name of the driver */
            name: string;
            /** @description The description of the driver */
            description: string | null;
            /** @description The version of the driver */
            version: string | null;
            /** @description The author of the driver */
            author: string | null;
            /**
             * Format: int32
             * @description The priority of the driver for autodiscovery
             */
            priority: number;
            /** @description The protocols the driver provides */
            protocols: components["schemas"]["DriverProtocol"][];
            /** @description The main CLI modes the driver supports */
            cliMainModes: string[];
            /** @description The hash of the source of the driver */
            sourceHash: string | null;
            /** @description Where the driver comes from (null for a driver which isn't loaded) */
            location: components["schemas"]["DriverLocation"] | null;
            /** @description The attributes the driver collects */
            attributes: components["schemas"]["DriverAttribute"][];
            /** @description The options the driver declares */
            options: components["schemas"]["DriverOption"][];
            /** @description The accesses the driver declares */
            accesses: components["schemas"]["DriverAccess"][];
        };
        /** @description Brief view of DeviceDriver (the default view of the lists, and the form of a reference) */
        DeviceDriverBrief: {
            /** @description The name of the driver */
            name: string;
            /** @description The description of the driver */
            description: string | null;
        };
        /**
         * @description The references of a representation which can be expanded (dotted paths for the nested ones)
         * @enum {string}
         */
        DeviceExpand: "mgmtDomain" | "driver" | "accesses.globalCredentialSet" | "accesses.globalCredentialSet.mgmtDomain" | "accesses.globalCredentialSet.usernameVault.vaultInstance" | "accesses.globalCredentialSet.passwordVault.vaultInstance" | "accesses.globalCredentialSet.superPasswordVault.vaultInstance" | "accesses.globalCredentialSet.privateKeyVault.vaultInstance" | "accesses.globalCredentialSet.communityVault.vaultInstance" | "accesses.globalCredentialSet.authKeyVault.vaultInstance" | "accesses.globalCredentialSet.privKeyVault.vaultInstance" | "accesses.specificCredentialSet.mgmtDomain" | "accesses.specificCredentialSet.usernameVault.vaultInstance" | "accesses.specificCredentialSet.passwordVault.vaultInstance" | "accesses.specificCredentialSet.superPasswordVault.vaultInstance" | "accesses.specificCredentialSet.privateKeyVault.vaultInstance" | "accesses.specificCredentialSet.communityVault.vaultInstance" | "accesses.specificCredentialSet.authKeyVault.vaultInstance" | "accesses.specificCredentialSet.privKeyVault.vaultInstance" | "ownerGroups";
        /** @description Device family (driver and family) with its number of devices */
        DeviceFamily: {
            /** @description The device driver (with its name only if it isn't loaded) */
            driver: components["schemas"]["DeviceDriverBrief"] | null;
            /** @description The family (null for the devices which have none) */
            family: string | null;
            /**
             * Format: int64
             * @description The number of devices of the driver and family
             */
            deviceCount: number;
        };
        /**
         * @description The references of a representation which can be expanded (dotted paths for the nested ones)
         * @enum {string}
         */
        DeviceFamilyExpand: "driver";
        /** @description Network interface of a device */
        DeviceInterface: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The display name (the name of the interface) */
            display: string;
            /** @description The name of the interface */
            name: string;
            /** @description The description */
            description: string | null;
            /** @description Whether the interface is enabled */
            enabled: boolean;
            /** @description Whether the interface is a level 3 one */
            level3: boolean;
            /** @description The VRF the interface belongs to (empty for the default one) */
            vrf: string | null;
            /** @description The virtual device the interface belongs to (empty if none) */
            virtualDevice: string | null;
            /** @description The MAC address (00:11:22:33:44:55) */
            macAddress: string | null;
            /** @description The IP addresses (IPv4 first) */
            ipAddresses: components["schemas"]["IpAddress"][];
        };
        /** @description Brief view of DeviceInterface (the default view of the lists, and the form of a reference) */
        DeviceInterfaceBrief: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The display name (the name of the interface) */
            display: string;
            /** @description The name of the interface */
            name: string;
            /** @description The description */
            description: string | null;
            /** @description Whether the interface is enabled */
            enabled: boolean;
        };
        /** @description Hardware module of a device */
        DeviceModule: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The display name (the slot and the part number) */
            display: string;
            /** @description The slot */
            slot: string | null;
            /** @description The part number */
            partNumber: string;
            /** @description The serial number */
            serialNumber: string | null;
            /**
             * Format: date-time
             * @description When the module was first seen
             */
            firstSeenDate: Date | null;
            /**
             * Format: date-time
             * @description When the module was last seen
             */
            lastSeenDate: Date | null;
            /** @description Whether the module isn't in the device anymore (kept for the history) */
            removed: boolean;
        };
        /** @description Brief view of DeviceModule (the default view of the lists, and the form of a reference) */
        DeviceModuleBrief: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The display name (the slot and the part number) */
            display: string;
            /** @description The slot */
            slot: string | null;
            /** @description The part number */
            partNumber: string;
            /** @description The serial number */
            serialNumber: string | null;
            /** @description Whether the module isn't in the device anymore (kept for the history) */
            removed: boolean;
        };
        /**
         * @description Kind of network device:
         *     - `FIREWALL`: firewall
         *     - `LOADBALANCER`: load balancer
         *     - `ROUTER`: router
         *     - `SERVER`: server
         *     - `SWITCH`: switch
         *     - `SWITCHROUTER`: layer 3 switch
         *     - `ACCESSPOINT`: wireless access point
         *     - `WIRELESSCONTROLLER`: wireless controller
         *     - `CONSOLESERVER`: console server
         *     - `VOICEGATEWAY`: voice gateway
         *     - `UNKNOWN`: not known
         * @enum {string}
         */
        DeviceNetworkClass: "FIREWALL" | "LOADBALANCER" | "ROUTER" | "SERVER" | "SWITCH" | "SWITCHROUTER" | "ACCESSPOINT" | "WIRELESSCONTROLLER" | "CONSOLESERVER" | "UNKNOWN" | "VOICEGATEWAY";
        /** @description JSON merge patch (RFC 7396) of DeviceRequest: the properties to change only; null clears an optional one, a list is replaced as a whole */
        DevicePatch: {
            /** @description The management address (IP address or host name) */
            mgmtAddress?: string;
            /** @description The management domain */
            mgmtDomain?: components["schemas"]["RefId"];
            /** @description The status */
            status?: components["schemas"]["DeviceStatus"] | null;
            /** @description The comments */
            comments?: string | null;
            /** @description The tags */
            tags?: string[] | null;
            /** @description The values of the options of the driver */
            options?: {
                [key: string]: unknown;
            } | null;
            /** @description The settings of the accesses (an access which is not listed gets its default settings) */
            accesses?: components["schemas"]["DeviceAccessRequest"][] | null;
        };
        /** @description Editable properties of a device */
        DeviceRequest: {
            /** @description The management address (IP address or host name) */
            mgmtAddress: string;
            /** @description The management domain */
            mgmtDomain: components["schemas"]["RefId"];
            /**
             * @description The status
             * @default INPRODUCTION
             */
            status?: components["schemas"]["DeviceStatus"] | null;
            /** @description The comments */
            comments?: string | null;
            /** @description The tags */
            tags?: string[] | null;
            /** @description The values of the options of the driver */
            options?: {
                [key: string]: unknown;
            } | null;
            /** @description The settings of the accesses (an access which is not listed gets its default settings) */
            accesses?: components["schemas"]["DeviceAccessRequest"][] | null;
        };
        /**
         * @description Administrative status of a device:
         *     - `INPRODUCTION`: in production
         *     - `PREPRODUCTION`: in pre-production
         *     - `DISABLED`: disabled: no snapshot, script nor compliance check
         * @enum {string}
         */
        DeviceStatus: "DISABLED" | "INPRODUCTION" | "PREPRODUCTION";
        /** @description Device tag with its number of devices */
        DeviceTag: {
            /** @description The tag */
            name: string;
            /**
             * Format: int64
             * @description The number of devices having the tag
             */
            deviceCount: number;
        };
        /** @description Diagnostic (data collected from devices) */
        Diagnostic: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The path of the diagnostic */
            url: string;
            /** @description The display name */
            display: string;
            /**
             * Format: int64
             * @description The revision, incremented on each change (the ETag)
             */
            revision: number;
            /**
             * Format: date-time
             * @description The date of the last change
             */
            changeDate: Date | null;
            /** @description The name */
            name: string;
            /** @description SIMPLE (CLI command), JAVASCRIPT or PYTHON */
            type: components["schemas"]["DiagnosticType"];
            /** @description The type of the result: TEXT, LONGTEXT, NUMERIC or BINARY */
            resultType: components["schemas"]["DiagnosticResultType"] | null;
            /** @description Whether the diagnostic is run */
            enabled: boolean;
            /** @description The group of devices the diagnostic is run on (null for none) */
            targetGroup: components["schemas"]["GroupBrief"] | null;
            /** @description The script (JAVASCRIPT and PYTHON) */
            script: string | null;
            /** @description The driver the command is for, with its name only if it isn't loaded (SIMPLE; null if it has none: it doesn't run) */
            driver: components["schemas"]["DeviceDriverBrief"] | null;
            /** @description The CLI mode the command is run in (SIMPLE) */
            cliMode: string | null;
            /** @description The CLI command (SIMPLE) */
            command: string | null;
            /** @description The regular expression replaced in the output (SIMPLE) */
            modifierPattern: string | null;
            /** @description The replacement of the pattern (SIMPLE) */
            modifierReplacement: string | null;
        };
        /** @description Brief view of Diagnostic (the default view of the lists, and the form of a reference) */
        DiagnosticBrief: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The path of the diagnostic */
            url: string;
            /** @description The display name */
            display: string;
            /** @description The name */
            name: string;
            /** @description SIMPLE (CLI command), JAVASCRIPT or PYTHON */
            type: components["schemas"]["DiagnosticType"];
            /** @description The type of the result: TEXT, LONGTEXT, NUMERIC or BINARY */
            resultType: components["schemas"]["DiagnosticResultType"] | null;
            /** @description Whether the diagnostic is run */
            enabled: boolean;
        };
        /**
         * @description The references of a representation which can be expanded (dotted paths for the nested ones)
         * @enum {string}
         */
        DiagnosticExpand: "targetGroup" | "driver";
        /** @description JSON merge patch (RFC 7396) of DiagnosticRequest: the properties to change only; null clears an optional one, a list is replaced as a whole */
        DiagnosticPatch: {
            /** @description The name */
            name?: string;
            /** @description SIMPLE, JAVASCRIPT or PYTHON (it can't change) */
            type?: components["schemas"]["DiagnosticType"];
            /** @description The type of the result: TEXT, LONGTEXT, NUMERIC or BINARY */
            resultType?: components["schemas"]["DiagnosticResultType"];
            /** @description Whether the diagnostic is run */
            enabled?: boolean | null;
            /** @description The target group: its ID, or an object with its ID (such as the one read) */
            targetGroup?: components["schemas"]["RefId"] | null;
            /** @description The script (JAVASCRIPT and PYTHON: required; refused for SIMPLE) */
            script?: string | null;
            /** @description The name of the driver the command is for: the diagnostic only runs on the devices with this driver (SIMPLE: required) */
            driver?: components["schemas"]["DriverRef"] | null;
            /** @description The CLI mode the command is run in (SIMPLE: required) */
            cliMode?: string | null;
            /** @description The CLI command (SIMPLE: required) */
            command?: string | null;
            /** @description The regular expression replaced in the output (SIMPLE; null: none) */
            modifierPattern?: string | null;
            /** @description The replacement of the pattern (SIMPLE; null: empty) */
            modifierReplacement?: string | null;
        };
        /** @description Definition of a diagnostic (a property which doesn't apply to its type is refused) */
        DiagnosticRequest: {
            /** @description The name */
            name: string;
            /** @description SIMPLE, JAVASCRIPT or PYTHON (it can't change) */
            type: components["schemas"]["DiagnosticType"];
            /** @description The type of the result: TEXT, LONGTEXT, NUMERIC or BINARY */
            resultType: components["schemas"]["DiagnosticResultType"];
            /**
             * @description Whether the diagnostic is run
             * @default false
             */
            enabled?: boolean | null;
            /** @description The target group: its ID, or an object with its ID (such as the one read) */
            targetGroup?: components["schemas"]["RefId"] | null;
            /** @description The script (JAVASCRIPT and PYTHON: required; refused for SIMPLE) */
            script?: string | null;
            /** @description The name of the driver the command is for: the diagnostic only runs on the devices with this driver (SIMPLE: required) */
            driver?: components["schemas"]["DriverRef"] | null;
            /** @description The CLI mode the command is run in (SIMPLE: required) */
            cliMode?: string | null;
            /** @description The CLI command (SIMPLE: required) */
            command?: string | null;
            /** @description The regular expression replaced in the output (SIMPLE; null: none) */
            modifierPattern?: string | null;
            /** @description The replacement of the pattern (SIMPLE; null: empty) */
            modifierReplacement?: string | null;
        };
        /** @description Result of a diagnostic on a device */
        DiagnosticResult: {
            /** @description The name of the diagnostic */
            display: string;
            /** @description The diagnostic */
            diagnostic: components["schemas"]["DiagnosticBrief"];
            /** @description The type of the value: TEXT, LONGTEXT, NUMERIC or BINARY */
            type: components["schemas"]["DiagnosticResultType"];
            /** @description The value (a string, a number or a boolean) */
            value: (string | number | boolean) | null;
            /**
             * Format: date-time
             * @description When the diagnostic first gave this value
             */
            creationDate: Date | null;
            /**
             * Format: date-time
             * @description When the diagnostic last gave this value
             */
            lastCheckDate: Date | null;
        };
        /**
         * @description The references of a representation which can be expanded (dotted paths for the nested ones)
         * @enum {string}
         */
        DiagnosticResultExpand: "diagnostic" | "diagnostic.targetGroup" | "diagnostic.driver";
        /**
         * @description Type of the result of a diagnostic:
         *     - `TEXT`: short text
         *     - `LONGTEXT`: long text
         *     - `NUMERIC`: number
         *     - `BINARY`: true or false
         * @enum {string}
         */
        DiagnosticResultType: "TEXT" | "LONGTEXT" | "NUMERIC" | "BINARY";
        /** @description Options of a run of the diagnostics of a device */
        DiagnosticRunRequest: {
            /**
             * @description Whether to check the compliance after the diagnostics
             * @default true
             */
            checkCompliance?: boolean | null;
            /** @description The comments of the task */
            comments?: string | null;
            /**
             * @description The type of schedule
             * @default ASAP
             */
            scheduleType?: components["schemas"]["TaskScheduleType"] | null;
            /**
             * Format: date-time
             * @description The reference date of the schedule: when to run the task (AT, required, at least one minute from now), or when its recurrence starts
             */
            scheduleReference?: Date | null;
            /**
             * Format: int32
             * @description The factor of the recurrence (2 with DAILY: every other day)
             * @default 1
             */
            scheduleFactor?: number | null;
            /**
             * Format: int32
             * @description The priority, from 1 to 9 (more is better)
             * @default 5
             */
            priority?: number | null;
            /**
             * @description Whether to record a debug log of the execution
             * @default false
             */
            debugEnabled?: boolean | null;
        };
        /**
         * @description Type of diagnostic:
         *     - `SIMPLE`: the output of a CLI command
         *     - `JAVASCRIPT`: a JavaScript script
         *     - `PYTHON`: a Python script
         * @enum {string}
         */
        DiagnosticType: "SIMPLE" | "JAVASCRIPT" | "PYTHON";
        /** @description Device domain */
        Domain: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The path of the domain */
            url: string;
            /** @description The display name */
            display: string;
            /**
             * Format: int64
             * @description The revision, incremented on each change (the ETag)
             */
            revision: number;
            /**
             * Format: date-time
             * @description The date of the last change
             */
            changeDate: Date | null;
            /** @description The name */
            name: string;
            /** @description The description */
            description: string | null;
            /** @description The IPv4 address of Netshot as seen by the devices of the domain */
            server4Address: string | null;
            /** @description The IPv6 address of Netshot as seen by the devices of the domain */
            server6Address: string | null;
        };
        /** @description Brief view of Domain (the default view of the lists, and the form of a reference) */
        DomainBrief: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The path of the domain */
            url: string;
            /** @description The display name */
            display: string;
            /** @description The name */
            name: string;
            /** @description The description */
            description: string | null;
        };
        /** @description JSON merge patch (RFC 7396) of DomainRequest: the properties to change only; null clears an optional one, a list is replaced as a whole */
        DomainPatch: {
            /** @description The name */
            name?: string;
            /** @description The description (null: none) */
            description?: string | null;
            /** @description The IPv4 address of Netshot as seen by the devices of the domain (null: none; at least one of the two addresses is required) */
            server4Address?: string | null;
            /** @description The IPv6 address of Netshot as seen by the devices of the domain (null: none; at least one of the two addresses is required) */
            server6Address?: string | null;
        };
        /** @description Definition of a device domain */
        DomainRequest: {
            /** @description The name */
            name: string;
            /** @description The description (null: none) */
            description?: string | null;
            /** @description The IPv4 address of Netshot as seen by the devices of the domain (null: none; at least one of the two addresses is required) */
            server4Address?: string | null;
            /** @description The IPv6 address of Netshot as seen by the devices of the domain (null: none; at least one of the two addresses is required) */
            server6Address?: string | null;
        };
        /** @description Access (connection method) a driver declares */
        DriverAccess: {
            /** @description The name */
            name: string;
            /** @description The protocol */
            protocol: components["schemas"]["DriverProtocol"];
            /** @description The description */
            description: string | null;
            /**
             * Format: int32
             * @description The default port
             */
            defaultPort: number;
            /** @description The group of alternative accesses */
            group: string | null;
            /**
             * Format: int32
             * @description The priority within the group
             */
            priority: number;
        };
        /** @description Attribute a driver declares (of the devices or of their configurations) */
        DriverAttribute: {
            /** @description The name */
            name: string;
            /** @description The title */
            title: string | null;
            /** @description The type of the values */
            type: components["schemas"]["AttributeType"];
            /** @description The level (device or configuration) */
            level: components["schemas"]["AttributeLevel"];
            /** @description Whether the values can be compared */
            comparable: boolean;
            /** @description Whether the values can be searched */
            searchable: boolean;
            /** @description Whether the values can be checked by compliance rules */
            checkable: boolean;
        };
        /** @description Where a driver is loaded from */
        DriverLocation: {
            /** @description The type of location */
            type: components["schemas"]["DriverLocationType"];
            /** @description The name of the file */
            fileName: string | null;
        };
        /**
         * @description Where a driver comes from:
         *     - `EMBEDDED`: the drivers shipped with Netshot
         *     - `FILE`: a file of the user drivers folder
         * @enum {string}
         */
        DriverLocationType: "EMBEDDED" | "FILE";
        /** @description Option a driver declares (set per device) */
        DriverOption: {
            /** @description The name */
            name: string;
            /** @description The title */
            title: string | null;
            /** @description The type of the values */
            type: components["schemas"]["DriverValueType"];
            /** @description The valid choices of a text option */
            choices: string[] | null;
            /** @description The default value */
            defaultValue: (string | number | boolean) | null;
        };
        /**
         * @description Protocol of an access to a device:
         *     - `SSH`: SSH
         *     - `TELNET`: Telnet
         *     - `SNMP_V1`: SNMP v1
         *     - `SNMP_V2C`: SNMP v2c
         *     - `SNMP_V3`: SNMP v3
         *     - `HTTP`: HTTP
         *     - `HTTPS`: HTTPS
         * @enum {string}
         */
        DriverProtocol: "TELNET" | "SSH" | "SNMP_V1" | "SNMP_V2C" | "SNMP_V3" | "HTTP" | "HTTPS";
        /** @description Reference to a device driver: its name, or an object with its name (such as the one read) */
        DriverRef: string | components["schemas"]["DriverRefObject"];
        /** @description A reference to a device driver by its name */
        DriverRefObject: {
            /** @description The name of the driver */
            name: string;
        };
        /**
         * @description Type of an option of a driver, or of an input of a script:
         *     - `TEXT`: text
         *     - `BOOLEAN`: true or false
         * @enum {string}
         */
        DriverValueType: "TEXT" | "BOOLEAN";
        /** @description Exemption of a device from a compliance rule */
        Exemption: {
            /** @description The exempted device */
            device: components["schemas"]["DeviceBrief"];
            /**
             * Format: date-time
             * @description When the exemption ends
             */
            expirationDate: Date | null;
        };
        /**
         * @description The references of a representation which can be expanded (dotted paths for the nested ones)
         * @enum {string}
         */
        ExemptionExpand: "device" | "device.mgmtDomain" | "device.driver" | "device.accesses.globalCredentialSet" | "device.accesses.globalCredentialSet.mgmtDomain" | "device.accesses.globalCredentialSet.usernameVault.vaultInstance" | "device.accesses.globalCredentialSet.passwordVault.vaultInstance" | "device.accesses.globalCredentialSet.superPasswordVault.vaultInstance" | "device.accesses.globalCredentialSet.privateKeyVault.vaultInstance" | "device.accesses.globalCredentialSet.communityVault.vaultInstance" | "device.accesses.globalCredentialSet.authKeyVault.vaultInstance" | "device.accesses.globalCredentialSet.privKeyVault.vaultInstance" | "device.accesses.specificCredentialSet.mgmtDomain" | "device.accesses.specificCredentialSet.usernameVault.vaultInstance" | "device.accesses.specificCredentialSet.passwordVault.vaultInstance" | "device.accesses.specificCredentialSet.superPasswordVault.vaultInstance" | "device.accesses.specificCredentialSet.privateKeyVault.vaultInstance" | "device.accesses.specificCredentialSet.communityVault.vaultInstance" | "device.accesses.specificCredentialSet.authKeyVault.vaultInstance" | "device.accesses.specificCredentialSet.privKeyVault.vaultInstance" | "device.ownerGroups";
        /** @description Exemption of a device from a compliance rule */
        ExemptionRequest: {
            /** @description The ID of the exempted device (the object of a previous read is accepted too) */
            device: components["schemas"]["RefId"];
            /**
             * Format: date-time
             * @description When the exemption ends
             */
            expirationDate: Date;
        };
        /** @description Set of exemptions of a compliance rule */
        ExemptionsRequest: {
            /** @description The exemptions (an empty list removes them all) */
            results: components["schemas"]["ExemptionRequest"][];
            /** @description The path of the next page, in a list which is sent back: it must be null (400 otherwise), as the whole set is replaced */
            next?: string | null;
        };
        /** @description The details by parameter or property, if any */
        FieldError: {
            /** @description The name of the query parameter, or the path of the property in the request body */
            field: string | null;
            /** @description The description of the error */
            message: string | null;
        };
        /** @description Device group */
        Group: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The path of the group */
            url: string;
            /** @description The display name */
            display: string;
            /**
             * Format: int64
             * @description The revision, incremented on each change (the ETag)
             */
            revision: number;
            /**
             * Format: date-time
             * @description The date of the last change
             */
            changeDate: Date | null;
            /** @description The name */
            name: string;
            /** @description The folder */
            folder: string | null;
            /** @description STATIC or DYNAMIC */
            type: components["schemas"]["GroupType"];
            /** @description Whether the group is hidden from the reports */
            hiddenFromReports: boolean;
            /** @description The query selecting the devices of a dynamic group (null for a static group) */
            query: string | null;
        };
        /** @description Brief view of Group (the default view of the lists, and the form of a reference) */
        GroupBrief: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The path of the group */
            url: string;
            /** @description The display name */
            display: string;
            /** @description The name */
            name: string;
            /** @description The folder */
            folder: string | null;
            /** @description STATIC or DYNAMIC */
            type: components["schemas"]["GroupType"];
        };
        /** @description JSON merge patch (RFC 7396) of GroupRequest: the properties to change only; null clears an optional one, a list is replaced as a whole */
        GroupPatch: {
            /** @description The name */
            name?: string;
            /** @description The folder (null: none) */
            folder?: string | null;
            /** @description STATIC or DYNAMIC (it can't change) */
            type?: components["schemas"]["GroupType"];
            /** @description Whether the group is hidden from the reports */
            hiddenFromReports?: boolean | null;
            /** @description The query selecting the devices of a dynamic group (required for a dynamic group; empty to select all the devices) */
            query?: string | null;
            /** @description The devices of a static group, in order (write-only: absent means unchanged) */
            devices?: components["schemas"]["RefId"][] | null;
        };
        /** @description Definition of a device group */
        GroupRequest: {
            /** @description The name */
            name: string;
            /** @description The folder (null: none) */
            folder?: string | null;
            /** @description STATIC or DYNAMIC (it can't change) */
            type: components["schemas"]["GroupType"];
            /**
             * @description Whether the group is hidden from the reports
             * @default false
             */
            hiddenFromReports?: boolean | null;
            /** @description The query selecting the devices of a dynamic group (required for a dynamic group; empty to select all the devices) */
            query?: string | null;
            /** @description The devices of a static group, in order (write-only: absent means unchanged) */
            devices?: components["schemas"]["RefId"][] | null;
        };
        /**
         * @description Type of device group:
         *     - `STATIC`: a fixed list of devices
         *     - `DYNAMIC`: the devices matching a query
         * @enum {string}
         */
        GroupType: "STATIC" | "DYNAMIC";
        /** @description Hardware compliance rule */
        HardwareRule: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The path of the rule */
            url: string;
            /** @description The display name */
            display: string;
            /**
             * Format: int64
             * @description The revision, incremented on each change (the ETag)
             */
            revision: number;
            /**
             * Format: date-time
             * @description The date of the last change
             */
            changeDate: Date | null;
            /** @description The part number of the modules */
            partNumber: string | null;
            /**
             * Format: date
             * @description The end-of-sale date of the matching modules
             */
            eosDate: string | null;
            /**
             * Format: date
             * @description The end-of-life date of the matching modules
             */
            eolDate: string | null;
            /** @description The group the rule applies to (null for all the devices) */
            targetGroup: components["schemas"]["GroupBrief"] | null;
            /** @description The driver of the devices (null for any) */
            driver: components["schemas"]["DeviceDriverBrief"] | null;
            /** @description The family of the devices (empty for any) */
            family: string | null;
            /** @description Whether the family is a regular expression */
            familyRegExp: boolean;
            /** @description Whether the part number is a regular expression */
            partNumberRegExp: boolean;
        };
        /** @description Brief view of HardwareRule (the default view of the lists, and the form of a reference) */
        HardwareRuleBrief: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The path of the rule */
            url: string;
            /** @description The display name */
            display: string;
            /** @description The part number of the modules */
            partNumber: string | null;
            /**
             * Format: date
             * @description The end-of-sale date of the matching modules
             */
            eosDate: string | null;
            /**
             * Format: date
             * @description The end-of-life date of the matching modules
             */
            eolDate: string | null;
            /** @description The group the rule applies to (null for all the devices) */
            targetGroup: components["schemas"]["GroupBrief"] | null;
            /** @description The driver of the devices (null for any) */
            driver: components["schemas"]["DeviceDriverBrief"] | null;
            /** @description The family of the devices (empty for any) */
            family: string | null;
            /** @description Whether the family is a regular expression */
            familyRegExp: boolean;
            /** @description Whether the part number is a regular expression */
            partNumberRegExp: boolean;
        };
        /**
         * @description The references of a representation which can be expanded (dotted paths for the nested ones)
         * @enum {string}
         */
        HardwareRuleExpand: "targetGroup" | "driver";
        /** @description JSON merge patch (RFC 7396) of HardwareRuleRequest: the properties to change only; null clears an optional one, a list is replaced as a whole */
        HardwareRulePatch: {
            /** @description The part number of the modules (null: any) */
            partNumber?: string | null;
            /**
             * Format: date
             * @description The end-of-sale date of the matching modules (null: none)
             */
            eosDate?: string | null;
            /**
             * Format: date
             * @description The end-of-life date of the matching modules (null: none)
             */
            eolDate?: string | null;
            /** @description The ID of the group the rule applies to (null: all the devices) */
            targetGroup?: components["schemas"]["RefId"] | null;
            /** @description The name of the driver of the devices (null: any) */
            driver?: components["schemas"]["DriverRef"] | null;
            /** @description The family of the devices (null: any) */
            family?: string | null;
            /** @description Whether the family is a regular expression */
            familyRegExp?: boolean | null;
            /** @description Whether the part number is a regular expression */
            partNumberRegExp?: boolean | null;
        };
        /** @description Definition of a hardware compliance rule */
        HardwareRuleRequest: {
            /** @description The part number of the modules (null: any) */
            partNumber?: string | null;
            /**
             * Format: date
             * @description The end-of-sale date of the matching modules (null: none)
             */
            eosDate?: string | null;
            /**
             * Format: date
             * @description The end-of-life date of the matching modules (null: none)
             */
            eolDate?: string | null;
            /** @description The ID of the group the rule applies to (null: all the devices) */
            targetGroup?: components["schemas"]["RefId"] | null;
            /** @description The name of the driver of the devices (null: any) */
            driver?: components["schemas"]["DriverRef"] | null;
            /** @description The family of the devices (null: any) */
            family?: string | null;
            /**
             * @description Whether the family is a regular expression
             * @default false
             */
            familyRegExp?: boolean | null;
            /**
             * @description Whether the part number is a regular expression
             * @default false
             */
            partNumberRegExp?: boolean | null;
        };
        /** @description Liveness and readiness of the server */
        Health: {
            /**
             * @description UP if all the services of the server are running and healthy, DOWN otherwise
             * @enum {string}
             */
            status: "UP" | "DOWN";
        };
        /** @description Hook (action run when an event occurs) */
        Hook: {
            /** @description The type */
            type: string;
        } & components["schemas"]["WebHook"];
        /** @description Brief view of Hook */
        HookBrief: components["schemas"]["WebHookBrief"];
        /** @description JSON merge patch (RFC 7396) of HookRequest: the properties to change only; null clears an optional one, a list is replaced as a whole */
        HookPatch: components["schemas"]["WebHookPatch"];
        /** @description Definition of a hook */
        HookRequest: {
            /** @description The type */
            type: string;
        } & components["schemas"]["WebHookRequest"];
        /** @description Event which triggers a hook */
        HookTrigger: {
            /** @description The kind of event (POST_TASK: a task has finished) */
            type: components["schemas"]["HookTriggerType"];
            /** @description What the event is about (for POST_TASK: the type of task, such as TAKE_SNAPSHOT) */
            item: string;
        };
        /**
         * @description Event which triggers a hook:
         *     - `POST_TASK`: the end of a task (of the type given by the item)
         * @enum {string}
         */
        HookTriggerType: "POST_TASK";
        /**
         * @description How the certificate of an HTTPS server is trusted:
         *     - `SYSTEM_TRUSTSTORE`: issued by an authority of the system trust store, for this host name
         *     - `CUSTOM_CA`: issued by the given authority, for this host name
         *     - `TRUST_ANY`: any certificate (no verification)
         * @enum {string}
         */
        HttpsCaTrustMode: "TRUST_ANY" | "SYSTEM_TRUSTSTORE" | "CUSTOM_CA";
        /** @description IP address of an interface of a device */
        IpAddress: {
            /** @description The address */
            ip: string;
            /**
             * Format: int32
             * @description The prefix length
             */
            prefixLength: number;
            /**
             * Format: int32
             * @description The IP version (4 or 6)
             */
            version: number;
            /** @description The usage of the address */
            usage: components["schemas"]["IpAddressUsage"] | null;
        };
        /**
         * @description Usage of an IP address of an interface:
         *     - `PRIMARY`: primary address
         *     - `SECONDARY`: secondary address
         *     - `VRRP`: VRRP virtual address
         *     - `HSRP`: HSRP virtual address
         *     - `SECONDARYVRRP`: secondary VRRP virtual address
         *     - `SECONDARYHSRP`: secondary HSRP virtual address
         * @enum {string}
         */
        IpAddressUsage: "PRIMARY" | "SECONDARY" | "VRRP" | "HSRP" | "SECONDARYVRRP" | "SECONDARYHSRP";
        /** @description Compliance rule checked by a JavaScript script */
        JavaScriptRule: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The path of the rule */
            url: string;
            /** @description The display name */
            display: string;
            /**
             * Format: int64
             * @description The revision, incremented on each change (the ETag)
             */
            revision: number;
            /**
             * Format: date-time
             * @description The date of the last change
             */
            changeDate: Date | null;
            /**
             * @description The kind of rule (enum property replaced by openapi-typescript)
             * @enum {string}
             */
            type: "JAVASCRIPT";
            /** @description The name */
            name: string;
            /** @description Whether the rule is checked */
            enabled: boolean;
            /** @description The policy of the rule */
            policy: components["schemas"]["PolicyBrief"];
            /** @description The script */
            script: string | null;
        };
        /** @description Brief view of JavaScriptRule (the default view of the lists, and the form of a reference) */
        JavaScriptRuleBrief: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The path of the rule */
            url: string;
            /** @description The display name */
            display: string;
            /**
             * @description The kind of rule (enum property replaced by openapi-typescript)
             * @enum {string}
             */
            type: "JAVASCRIPT";
            /** @description The name */
            name: string;
            /** @description Whether the rule is checked */
            enabled: boolean;
        };
        /** @description JSON merge patch (RFC 7396) of JavaScriptRuleRequest: the properties to change only; null clears an optional one, a list is replaced as a whole */
        JavaScriptRulePatch: {
            /**
             * @description The type
             * @enum {string}
             */
            type?: "JAVASCRIPT";
            /** @description The name */
            name?: string;
            /** @description Whether the rule is checked */
            enabled?: boolean | null;
            /** @description The ID of the policy (required to create a rule; it can't change) */
            policy?: components["schemas"]["RefId"] | null;
            /** @description The script (null: the template script) */
            script?: string | null;
        };
        /** @description Definition of a JavaScript compliance rule */
        JavaScriptRuleRequest: {
            /**
             * @description The type (enum property replaced by openapi-typescript)
             * @enum {string}
             */
            type: "JAVASCRIPT";
            /** @description The name */
            name: string;
            /**
             * @description Whether the rule is checked
             * @default false
             */
            enabled?: boolean | null;
            /** @description The ID of the policy (required to create a rule; it can't change) */
            policy?: components["schemas"]["RefId"] | null;
            /** @description The script (null: the template script) */
            script?: string | null;
        };
        ListResponseApiToken: {
            /**
             * Format: int64
             * @description Total number of matching items; absent unless count=true (always given by a list without paging)
             */
            count?: number;
            /**
             * Format: int32
             * @description Maximum number of items of the page (0: all the items)
             */
            limit: number;
            /** @description Path of the next page (with its cursor); null on the last page */
            next: string | null;
            /** @description The items of the page, in their brief view by default (ApiToken with view=full) */
            results: components["schemas"]["ApiTokenBrief"][];
        };
        ListResponseClusterMember: {
            /**
             * Format: int64
             * @description Total number of matching items; absent unless count=true (always given by a list without paging)
             */
            count?: number;
            /**
             * Format: int32
             * @description Maximum number of items of the page (0: all the items)
             */
            limit: number;
            /** @description Path of the next page (with its cursor); null on the last page */
            next: string | null;
            /** @description The items of the page */
            results: components["schemas"]["ClusterMember"][];
        };
        ListResponseConfig: {
            /**
             * Format: int64
             * @description Total number of matching items; absent unless count=true (always given by a list without paging)
             */
            count?: number;
            /**
             * Format: int32
             * @description Maximum number of items of the page (0: all the items)
             */
            limit: number;
            /** @description Path of the next page (with its cursor); null on the last page */
            next: string | null;
            /** @description The items of the page, in their brief view by default (Config with view=full) */
            results: components["schemas"]["ConfigBrief"][];
        };
        ListResponseCredentialSet: {
            /**
             * Format: int64
             * @description Total number of matching items; absent unless count=true (always given by a list without paging)
             */
            count?: number;
            /**
             * Format: int32
             * @description Maximum number of items of the page (0: all the items)
             */
            limit: number;
            /** @description Path of the next page (with its cursor); null on the last page */
            next: string | null;
            /** @description The items of the page, in their brief view by default (CredentialSet with view=full) */
            results: components["schemas"]["CredentialSetBrief"][];
        };
        ListResponseDevice: {
            /**
             * Format: int64
             * @description Total number of matching items; absent unless count=true (always given by a list without paging)
             */
            count?: number;
            /**
             * Format: int32
             * @description Maximum number of items of the page (0: all the items)
             */
            limit: number;
            /** @description Path of the next page (with its cursor); null on the last page */
            next: string | null;
            /** @description The items of the page, in their brief view by default (Device with view=full) */
            results: components["schemas"]["DeviceBrief"][];
            /** @description The search query of a device list, as it is applied (canonical form); absent without query */
            query?: string | null;
        };
        ListResponseDeviceComplianceResult: {
            /**
             * Format: int64
             * @description Total number of matching items; absent unless count=true (always given by a list without paging)
             */
            count?: number;
            /**
             * Format: int32
             * @description Maximum number of items of the page (0: all the items)
             */
            limit: number;
            /** @description Path of the next page (with its cursor); null on the last page */
            next: string | null;
            /** @description The items of the page, in their brief view by default (DeviceComplianceResult with view=full) */
            results: components["schemas"]["DeviceComplianceResultBrief"][];
        };
        ListResponseDeviceDriver: {
            /**
             * Format: int64
             * @description Total number of matching items; absent unless count=true (always given by a list without paging)
             */
            count?: number;
            /**
             * Format: int32
             * @description Maximum number of items of the page (0: all the items)
             */
            limit: number;
            /** @description Path of the next page (with its cursor); null on the last page */
            next: string | null;
            /** @description The items of the page, in their brief view by default (DeviceDriver with view=full) */
            results: components["schemas"]["DeviceDriverBrief"][];
        };
        ListResponseDeviceFamily: {
            /**
             * Format: int64
             * @description Total number of matching items; absent unless count=true (always given by a list without paging)
             */
            count?: number;
            /**
             * Format: int32
             * @description Maximum number of items of the page (0: all the items)
             */
            limit: number;
            /** @description Path of the next page (with its cursor); null on the last page */
            next: string | null;
            /** @description The items of the page */
            results: components["schemas"]["DeviceFamily"][];
        };
        ListResponseDeviceInterface: {
            /**
             * Format: int64
             * @description Total number of matching items; absent unless count=true (always given by a list without paging)
             */
            count?: number;
            /**
             * Format: int32
             * @description Maximum number of items of the page (0: all the items)
             */
            limit: number;
            /** @description Path of the next page (with its cursor); null on the last page */
            next: string | null;
            /** @description The items of the page, in their brief view by default (DeviceInterface with view=full) */
            results: components["schemas"]["DeviceInterfaceBrief"][];
        };
        ListResponseDeviceModule: {
            /**
             * Format: int64
             * @description Total number of matching items; absent unless count=true (always given by a list without paging)
             */
            count?: number;
            /**
             * Format: int32
             * @description Maximum number of items of the page (0: all the items)
             */
            limit: number;
            /** @description Path of the next page (with its cursor); null on the last page */
            next: string | null;
            /** @description The items of the page, in their brief view by default (DeviceModule with view=full) */
            results: components["schemas"]["DeviceModuleBrief"][];
        };
        ListResponseDeviceTag: {
            /**
             * Format: int64
             * @description Total number of matching items; absent unless count=true (always given by a list without paging)
             */
            count?: number;
            /**
             * Format: int32
             * @description Maximum number of items of the page (0: all the items)
             */
            limit: number;
            /** @description Path of the next page (with its cursor); null on the last page */
            next: string | null;
            /** @description The items of the page */
            results: components["schemas"]["DeviceTag"][];
        };
        ListResponseDiagnostic: {
            /**
             * Format: int64
             * @description Total number of matching items; absent unless count=true (always given by a list without paging)
             */
            count?: number;
            /**
             * Format: int32
             * @description Maximum number of items of the page (0: all the items)
             */
            limit: number;
            /** @description Path of the next page (with its cursor); null on the last page */
            next: string | null;
            /** @description The items of the page, in their brief view by default (Diagnostic with view=full) */
            results: components["schemas"]["DiagnosticBrief"][];
        };
        ListResponseDiagnosticResult: {
            /**
             * Format: int64
             * @description Total number of matching items; absent unless count=true (always given by a list without paging)
             */
            count?: number;
            /**
             * Format: int32
             * @description Maximum number of items of the page (0: all the items)
             */
            limit: number;
            /** @description Path of the next page (with its cursor); null on the last page */
            next: string | null;
            /** @description The items of the page */
            results: components["schemas"]["DiagnosticResult"][];
        };
        ListResponseDomain: {
            /**
             * Format: int64
             * @description Total number of matching items; absent unless count=true (always given by a list without paging)
             */
            count?: number;
            /**
             * Format: int32
             * @description Maximum number of items of the page (0: all the items)
             */
            limit: number;
            /** @description Path of the next page (with its cursor); null on the last page */
            next: string | null;
            /** @description The items of the page, in their brief view by default (Domain with view=full) */
            results: components["schemas"]["DomainBrief"][];
        };
        ListResponseExemption: {
            /**
             * Format: int64
             * @description Total number of matching items; absent unless count=true (always given by a list without paging)
             */
            count?: number;
            /**
             * Format: int32
             * @description Maximum number of items of the page (0: all the items)
             */
            limit: number;
            /** @description Path of the next page (with its cursor); null on the last page */
            next: string | null;
            /** @description The items of the page */
            results: components["schemas"]["Exemption"][];
        };
        ListResponseGroup: {
            /**
             * Format: int64
             * @description Total number of matching items; absent unless count=true (always given by a list without paging)
             */
            count?: number;
            /**
             * Format: int32
             * @description Maximum number of items of the page (0: all the items)
             */
            limit: number;
            /** @description Path of the next page (with its cursor); null on the last page */
            next: string | null;
            /** @description The items of the page, in their brief view by default (Group with view=full) */
            results: components["schemas"]["GroupBrief"][];
        };
        ListResponseHardwareRule: {
            /**
             * Format: int64
             * @description Total number of matching items; absent unless count=true (always given by a list without paging)
             */
            count?: number;
            /**
             * Format: int32
             * @description Maximum number of items of the page (0: all the items)
             */
            limit: number;
            /** @description Path of the next page (with its cursor); null on the last page */
            next: string | null;
            /** @description The items of the page, in their brief view by default (HardwareRule with view=full) */
            results: components["schemas"]["HardwareRuleBrief"][];
        };
        ListResponseHook: {
            /**
             * Format: int64
             * @description Total number of matching items; absent unless count=true (always given by a list without paging)
             */
            count?: number;
            /**
             * Format: int32
             * @description Maximum number of items of the page (0: all the items)
             */
            limit: number;
            /** @description Path of the next page (with its cursor); null on the last page */
            next: string | null;
            /** @description The items of the page, in their brief view by default (Hook with view=full) */
            results: components["schemas"]["HookBrief"][];
        };
        ListResponsePartNumber: {
            /**
             * Format: int64
             * @description Total number of matching items; absent unless count=true (always given by a list without paging)
             */
            count?: number;
            /**
             * Format: int32
             * @description Maximum number of items of the page (0: all the items)
             */
            limit: number;
            /** @description Path of the next page (with its cursor); null on the last page */
            next: string | null;
            /** @description The items of the page */
            results: components["schemas"]["PartNumber"][];
        };
        ListResponsePolicy: {
            /**
             * Format: int64
             * @description Total number of matching items; absent unless count=true (always given by a list without paging)
             */
            count?: number;
            /**
             * Format: int32
             * @description Maximum number of items of the page (0: all the items)
             */
            limit: number;
            /** @description Path of the next page (with its cursor); null on the last page */
            next: string | null;
            /** @description The items of the page, in their brief view by default (Policy with view=full) */
            results: components["schemas"]["PolicyBrief"][];
        };
        ListResponseRule: {
            /**
             * Format: int64
             * @description Total number of matching items; absent unless count=true (always given by a list without paging)
             */
            count?: number;
            /**
             * Format: int32
             * @description Maximum number of items of the page (0: all the items)
             */
            limit: number;
            /** @description Path of the next page (with its cursor); null on the last page */
            next: string | null;
            /** @description The items of the page, in their brief view by default (Rule with view=full) */
            results: components["schemas"]["RuleBrief"][];
        };
        ListResponseScript: {
            /**
             * Format: int64
             * @description Total number of matching items; absent unless count=true (always given by a list without paging)
             */
            count?: number;
            /**
             * Format: int32
             * @description Maximum number of items of the page (0: all the items)
             */
            limit: number;
            /** @description Path of the next page (with its cursor); null on the last page */
            next: string | null;
            /** @description The items of the page, in their brief view by default (Script with view=full) */
            results: components["schemas"]["ScriptBrief"][];
        };
        ListResponseService: {
            /**
             * Format: int64
             * @description Total number of matching items; absent unless count=true (always given by a list without paging)
             */
            count?: number;
            /**
             * Format: int32
             * @description Maximum number of items of the page (0: all the items)
             */
            limit: number;
            /** @description Path of the next page (with its cursor); null on the last page */
            next: string | null;
            /** @description The items of the page */
            results: components["schemas"]["Service"][];
        };
        ListResponseSoftwareRule: {
            /**
             * Format: int64
             * @description Total number of matching items; absent unless count=true (always given by a list without paging)
             */
            count?: number;
            /**
             * Format: int32
             * @description Maximum number of items of the page (0: all the items)
             */
            limit: number;
            /** @description Path of the next page (with its cursor); null on the last page */
            next: string | null;
            /** @description The items of the page, in their brief view by default (SoftwareRule with view=full) */
            results: components["schemas"]["SoftwareRuleBrief"][];
        };
        ListResponseSoftwareVersion: {
            /**
             * Format: int64
             * @description Total number of matching items; absent unless count=true (always given by a list without paging)
             */
            count?: number;
            /**
             * Format: int32
             * @description Maximum number of items of the page (0: all the items)
             */
            limit: number;
            /** @description Path of the next page (with its cursor); null on the last page */
            next: string | null;
            /** @description The items of the page */
            results: components["schemas"]["SoftwareVersion"][];
        };
        ListResponseTask: {
            /**
             * Format: int64
             * @description Total number of matching items; absent unless count=true (always given by a list without paging)
             */
            count?: number;
            /**
             * Format: int32
             * @description Maximum number of items of the page (0: all the items)
             */
            limit: number;
            /** @description Path of the next page (with its cursor); null on the last page */
            next: string | null;
            /** @description The items of the page, in their brief view by default (Task with view=full) */
            results: components["schemas"]["TaskBrief"][];
        };
        ListResponseUser: {
            /**
             * Format: int64
             * @description Total number of matching items; absent unless count=true (always given by a list without paging)
             */
            count?: number;
            /**
             * Format: int32
             * @description Maximum number of items of the page (0: all the items)
             */
            limit: number;
            /** @description Path of the next page (with its cursor); null on the last page */
            next: string | null;
            /** @description The items of the page, in their brief view by default (User with view=full) */
            results: components["schemas"]["UserBrief"][];
        };
        ListResponseVaultInstance: {
            /**
             * Format: int64
             * @description Total number of matching items; absent unless count=true (always given by a list without paging)
             */
            count?: number;
            /**
             * Format: int32
             * @description Maximum number of items of the page (0: all the items)
             */
            limit: number;
            /** @description Path of the next page (with its cursor); null on the last page */
            next: string | null;
            /** @description The items of the page, in their brief view by default (VaultInstance with view=full) */
            results: components["schemas"]["VaultInstanceBrief"][];
        };
        /** @description Part number of modules with its number of modules */
        PartNumber: {
            /** @description The part number (empty for the modules which have none) */
            partNumber: string | null;
            /**
             * Format: int64
             * @description The number of modules with this part number, the ones removed from their device included
             */
            moduleCount: number;
        };
        /** @description Change of the password of the current user */
        PasswordChangeRequest: {
            /**
             * Format: password
             * @description The current password
             */
            currentPassword: string;
            /**
             * Format: password
             * @description The new password, which must comply with the password policy
             */
            newPassword: string;
        };
        /** @description Compliance policy */
        Policy: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The path of the policy */
            url: string;
            /** @description The display name */
            display: string;
            /**
             * Format: int64
             * @description The revision, incremented on each change (the ETag)
             */
            revision: number;
            /**
             * Format: date-time
             * @description The date of the last change
             */
            changeDate: Date | null;
            /** @description The name */
            name: string;
            /** @description The groups whose devices the policy applies to */
            targetGroups: components["schemas"]["GroupBrief"][];
        };
        /** @description Brief view of Policy (the default view of the lists, and the form of a reference) */
        PolicyBrief: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The path of the policy */
            url: string;
            /** @description The display name */
            display: string;
            /** @description The name */
            name: string;
        };
        /**
         * @description The references of a representation which can be expanded (dotted paths for the nested ones)
         * @enum {string}
         */
        PolicyExpand: "targetGroups";
        /** @description JSON merge patch (RFC 7396) of PolicyRequest: the properties to change only; null clears an optional one, a list is replaced as a whole */
        PolicyPatch: {
            /** @description The name */
            name?: string;
            /** @description The IDs of the groups the policy applies to (null: none); the compliance results of the devices of a group removed from the policy are deleted */
            targetGroups?: components["schemas"]["RefId"][] | null;
        };
        /** @description Definition of a compliance policy */
        PolicyRequest: {
            /** @description The name */
            name: string;
            /** @description The IDs of the groups the policy applies to (null: none); the compliance results of the devices of a group removed from the policy are deleted */
            targetGroups?: components["schemas"]["RefId"][] | null;
        };
        /** @description Error (RFC 9457 problem details) */
        Problem: {
            /** @description The URI of the kind of problem (urn:netshot:error:duplicate-domain..., or about:blank for a plain HTTP error) */
            type: string;
            /** @description The short description of the kind of problem */
            title: string | null;
            /**
             * Format: int32
             * @description The HTTP status
             */
            status: number;
            /** @description The description of this occurrence of the problem */
            detail: string | null;
            /** @description The path of the request */
            instance: string | null;
            /** @description The name of the Netshot error code (null for a plain HTTP error) */
            code: string | null;
            /**
             * Format: int32
             * @description The numeric Netshot error code (null for a plain HTTP error)
             */
            errorCode: number | null;
            /** @description The details by parameter or property, if any */
            errors: components["schemas"]["FieldError"][] | null;
        };
        /** @description Compliance rule checked by a Python script */
        PythonRule: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The path of the rule */
            url: string;
            /** @description The display name */
            display: string;
            /**
             * Format: int64
             * @description The revision, incremented on each change (the ETag)
             */
            revision: number;
            /**
             * Format: date-time
             * @description The date of the last change
             */
            changeDate: Date | null;
            /**
             * @description The kind of rule (enum property replaced by openapi-typescript)
             * @enum {string}
             */
            type: "PYTHON";
            /** @description The name */
            name: string;
            /** @description Whether the rule is checked */
            enabled: boolean;
            /** @description The policy of the rule */
            policy: components["schemas"]["PolicyBrief"];
            /** @description The script */
            script: string | null;
        };
        /** @description Brief view of PythonRule (the default view of the lists, and the form of a reference) */
        PythonRuleBrief: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The path of the rule */
            url: string;
            /** @description The display name */
            display: string;
            /**
             * @description The kind of rule (enum property replaced by openapi-typescript)
             * @enum {string}
             */
            type: "PYTHON";
            /** @description The name */
            name: string;
            /** @description Whether the rule is checked */
            enabled: boolean;
        };
        /** @description JSON merge patch (RFC 7396) of PythonRuleRequest: the properties to change only; null clears an optional one, a list is replaced as a whole */
        PythonRulePatch: {
            /**
             * @description The type
             * @enum {string}
             */
            type?: "PYTHON";
            /** @description The name */
            name?: string;
            /** @description Whether the rule is checked */
            enabled?: boolean | null;
            /** @description The ID of the policy (required to create a rule; it can't change) */
            policy?: components["schemas"]["RefId"] | null;
            /** @description The script (null: the template script) */
            script?: string | null;
        };
        /** @description Definition of a Python compliance rule */
        PythonRuleRequest: {
            /**
             * @description The type (enum property replaced by openapi-typescript)
             * @enum {string}
             */
            type: "PYTHON";
            /** @description The name */
            name: string;
            /**
             * @description Whether the rule is checked
             * @default false
             */
            enabled?: boolean | null;
            /** @description The ID of the policy (required to create a rule; it can't change) */
            policy?: components["schemas"]["RefId"] | null;
            /** @description The script (null: the template script) */
            script?: string | null;
        };
        /** @description Reference to another object: its ID, or an object with its ID (such as the one read) */
        RefId: number | components["schemas"]["RefObject"];
        /** @description A reference to an object by its ID */
        RefObject: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
        };
        /** @description Compliance rule */
        Rule: {
            /** @description The type */
            type: string;
        } & (components["schemas"]["TextRule"] | components["schemas"]["JavaScriptRule"] | components["schemas"]["PythonRule"]);
        /** @description Brief view of Rule */
        RuleBrief: components["schemas"]["TextRuleBrief"] | components["schemas"]["JavaScriptRuleBrief"] | components["schemas"]["PythonRuleBrief"];
        /**
         * @description The references of a representation which can be expanded (dotted paths for the nested ones)
         * @enum {string}
         */
        RuleExpand: "policy" | "policy.targetGroups" | "driver";
        /** @description JSON merge patch (RFC 7396) of RuleRequest: the properties to change only; null clears an optional one, a list is replaced as a whole */
        RulePatch: components["schemas"]["TextRulePatch"] | components["schemas"]["JavaScriptRulePatch"] | components["schemas"]["PythonRulePatch"];
        /** @description Definition of a compliance rule */
        RuleRequest: {
            /** @description The type */
            type: string;
        } & (components["schemas"]["TextRuleRequest"] | components["schemas"]["JavaScriptRuleRequest"] | components["schemas"]["PythonRuleRequest"]);
        /** @description Test of a compliance rule definition against a device */
        RuleTestRequest: {
            /** @description The definition of the rule to test (not stored; its name, policy and enabled flag are not used) */
            rule: components["schemas"]["RuleRequest"];
            /** @description The ID of the device to check the rule against */
            device: components["schemas"]["RefId"];
        };
        /** @description Result of the test of a compliance rule */
        RuleTestResult: {
            /** @description The result of the check */
            result: components["schemas"]["ComplianceResultValue"];
            /** @description What the check logged (including the script errors), null if the check did not run */
            log: string | null;
            /** @description The comment of the check */
            comment: string | null;
        };
        /** @description Command script */
        Script: {
            /**
             * Format: int64
             * @description The ID (0 for a script validated but not saved)
             */
            id: number;
            /** @description The path of the script (null for a script validated but not saved) */
            url: string | null;
            /** @description The display name */
            display: string;
            /**
             * Format: int64
             * @description The revision, incremented on each change (the ETag; 0 for a script validated but not saved)
             */
            revision: number;
            /**
             * Format: date-time
             * @description The date of the last change (null for a script validated but not saved)
             */
            changeDate: Date | null;
            /** @description The name */
            name: string;
            /** @description The folder */
            folder: string | null;
            /** @description The device driver the script is written for (with its name only if it isn't loaded) */
            driver: components["schemas"]["DeviceDriverBrief"] | null;
            /** @description The user who created the script */
            creator: string | null;
            /** @description The JavaScript code */
            script: string | null;
            /** @description The user inputs the script asks for, by name (null if they couldn't be extracted) */
            userInputDefinitions: {
                [key: string]: components["schemas"]["UserInputDefinition"];
            } | null;
        };
        /** @description Brief view of Script (the default view of the lists, and the form of a reference) */
        ScriptBrief: {
            /**
             * Format: int64
             * @description The ID (0 for a script validated but not saved)
             */
            id: number;
            /** @description The path of the script (null for a script validated but not saved) */
            url: string | null;
            /** @description The display name */
            display: string;
            /** @description The name */
            name: string;
            /** @description The folder */
            folder: string | null;
            /** @description The device driver the script is written for (with its name only if it isn't loaded) */
            driver: components["schemas"]["DeviceDriverBrief"] | null;
            /** @description The user who created the script */
            creator: string | null;
        };
        /**
         * @description The references of a representation which can be expanded (dotted paths for the nested ones)
         * @enum {string}
         */
        ScriptExpand: "driver";
        /** @description JSON merge patch (RFC 7396) of ScriptRequest: the properties to change only; null clears an optional one, a list is replaced as a whole */
        ScriptPatch: {
            /** @description The name */
            name?: string;
            /** @description The folder (null: the root folder) */
            folder?: string | null;
            /** @description The name of the device driver the script is written for */
            driver?: components["schemas"]["DriverRef"];
            /** @description The JavaScript code */
            script?: string;
        };
        /** @description Definition of a command script */
        ScriptRequest: {
            /** @description The name */
            name: string;
            /** @description The folder (null: the root folder) */
            folder?: string | null;
            /** @description The name of the device driver the script is written for */
            driver: components["schemas"]["DriverRef"];
            /** @description The JavaScript code */
            script: string;
        };
        /** @description Script to run on a device */
        ScriptRunRequest: {
            /** @description The saved script to run (instead of script and driver) */
            savedScript?: components["schemas"]["RefId"] | null;
            /** @description The text of the script to run */
            script?: string | null;
            /** @description The name of the driver the script is written for */
            driver?: components["schemas"]["DriverRef"] | null;
            /** @description The values of the inputs the script asks for (the secret ones included: they are stored encrypted, and erased when the task ends) */
            userInputValues?: {
                [key: string]: string;
            } | null;
            /** @description Where to read the values of secret inputs from (Vault references), by input name */
            secretInputs?: {
                [key: string]: components["schemas"]["VaultSecretRequest"];
            } | null;
            /**
             * @description Whether to take a snapshot after the script succeeds
             * @default false
             */
            runSnapshot?: boolean | null;
            /**
             * @description Whether to run the diagnostics after the script succeeds
             * @default false
             */
            runDiagnostics?: boolean | null;
            /**
             * @description Whether to check the compliance after the script succeeds
             * @default false
             */
            checkCompliance?: boolean | null;
            /** @description The comments of the task */
            comments?: string | null;
            /**
             * @description The type of schedule
             * @default ASAP
             */
            scheduleType?: components["schemas"]["TaskScheduleType"] | null;
            /**
             * Format: date-time
             * @description The reference date of the schedule: when to run the task (AT, required, at least one minute from now), or when its recurrence starts
             */
            scheduleReference?: Date | null;
            /**
             * Format: int32
             * @description The factor of the recurrence (2 with DAILY: every other day)
             * @default 1
             */
            scheduleFactor?: number | null;
            /**
             * Format: int32
             * @description The priority, from 1 to 9 (more is better)
             * @default 5
             */
            priority?: number | null;
            /**
             * @description Whether to record a debug log of the execution
             * @default false
             */
            debugEnabled?: boolean | null;
        };
        /** @description Service of the Netshot server */
        Service: {
            /** @description The name of the service, for display (e.g. Syslog server) */
            display: string;
            /** @description The identifier of the service, stable (e.g. syslog-server) */
            name: string;
            /** @description The state (NEW, STARTING, RUNNING, STOPPING, STOPPED or FAILED) */
            state: components["schemas"]["ServiceState"];
            /** @description Whether the service is running and works as expected */
            healthy: boolean;
            /** @description The error which made the service fail (null if none) */
            error: string | null;
            /** @description The statistics of the service (free-form, they depend on the service) */
            stats: {
                [key: string]: unknown;
            };
        };
        /**
         * @description State of a service of the server:
         *     - `NEW`: not started yet
         *     - `STARTING`: being started
         *     - `RUNNING`: started
         *     - `STOPPING`: being stopped
         *     - `STOPPED`: stopped
         *     - `FAILED`: failed to start or to stop
         * @enum {string}
         */
        ServiceState: "NEW" | "STARTING" | "RUNNING" | "STOPPING" | "STOPPED" | "FAILED";
        /** @description A user session (cookie-authenticated) */
        Session: {
            /** @description The path of the session */
            url: string;
            /**
             * Format: date-time
             * @description When the session was created (the login)
             */
            creationDate: Date;
            /**
             * Format: int32
             * @description The number of seconds of inactivity after which the session expires
             */
            maxIdleTime: number;
            /** @description The user of the session */
            user: components["schemas"]["CurrentUser"];
        };
        /** @description Credentials to log in: username and password, or OIDC authorization code */
        SessionRequest: {
            /** @description The user name (with the password) */
            username?: string | null;
            /**
             * Format: password
             * @description The password (with the user name)
             */
            password?: string | null;
            /**
             * Format: password
             * @description The new password, to change the password while logging in (required when the password of the user has expired)
             */
            newPassword?: string | null;
            /**
             * Format: password
             * @description The OIDC authorization code (with the redirect URI)
             */
            authorizationCode?: string | null;
            /** @description The redirect URI the authorization code was obtained with */
            redirectUri?: string | null;
        };
        /** @description Options of a snapshot of a device */
        SnapshotRequest: {
            /**
             * @description Whether to run the diagnostics after the snapshot
             * @default true
             */
            runDiagnostics?: boolean | null;
            /**
             * @description Whether to check the compliance after the snapshot
             * @default true
             */
            checkCompliance?: boolean | null;
            /** @description The comments of the task */
            comments?: string | null;
            /**
             * @description The type of schedule
             * @default ASAP
             */
            scheduleType?: components["schemas"]["TaskScheduleType"] | null;
            /**
             * Format: date-time
             * @description The reference date of the schedule: when to run the task (AT, required, at least one minute from now), or when its recurrence starts
             */
            scheduleReference?: Date | null;
            /**
             * Format: int32
             * @description The factor of the recurrence (2 with DAILY: every other day)
             * @default 1
             */
            scheduleFactor?: number | null;
            /**
             * Format: int32
             * @description The priority, from 1 to 9 (more is better)
             * @default 5
             */
            priority?: number | null;
            /**
             * @description Whether to record a debug log of the execution
             * @default false
             */
            debugEnabled?: boolean | null;
        };
        /**
         * @description SNMP v3 authentication protocol:
         *     - `NONE`: no authentication
         *     - `MD5`: HMAC-MD5-96
         *     - `SHA`: HMAC-SHA-96
         *     - `HMAC128SHA224`: HMAC-128-SHA-224
         *     - `HMAC192SHA256`: HMAC-192-SHA-256
         *     - `HMAC256SHA384`: HMAC-256-SHA-384
         *     - `HMAC384SHA512`: HMAC-384-SHA-512
         * @enum {string}
         */
        SnmpV3AuthProtocol: "NONE" | "MD5" | "SHA" | "HMAC128SHA224" | "HMAC192SHA256" | "HMAC256SHA384" | "HMAC384SHA512";
        /**
         * @description SNMP v3 privacy protocol:
         *     - `NONE`: no encryption
         *     - `DES`: DES
         *     - `DES3`: triple DES
         *     - `AES128`: AES with a 128-bit key
         *     - `AES192`: AES with a 192-bit key
         *     - `AES256`: AES with a 256-bit key
         * @enum {string}
         */
        SnmpV3PrivProtocol: "NONE" | "DES" | "DES3" | "AES128" | "AES192" | "AES256";
        /** @description Software compliance rule */
        SoftwareRule: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The path of the rule */
            url: string;
            /** @description The display name */
            display: string;
            /**
             * Format: int64
             * @description The revision, incremented on each change (the ETag)
             */
            revision: number;
            /**
             * Format: date-time
             * @description The date of the last change
             */
            changeDate: Date | null;
            /**
             * Format: int32
             * @description The position of the rule among the software rules, from 1 (checked first)
             */
            priority: number;
            /** @description The conformance level of the matching devices */
            level: components["schemas"]["ConformanceLevel"] | null;
            /** @description The group the rule applies to (null for all the devices) */
            targetGroup: components["schemas"]["GroupBrief"] | null;
            /** @description The driver of the devices (null for any) */
            driver: components["schemas"]["DeviceDriverBrief"] | null;
            /** @description The family of the devices (empty for any) */
            family: string | null;
            /** @description Whether the family is a regular expression */
            familyRegExp: boolean;
            /** @description The software version of the devices (empty for any) */
            softwareVersion: string | null;
            /** @description Whether the software version is a regular expression */
            softwareVersionRegExp: boolean;
            /** @description The part number of a module of the devices (empty for any) */
            partNumber: string | null;
            /** @description Whether the part number is a regular expression */
            partNumberRegExp: boolean;
        };
        /** @description Brief view of SoftwareRule (the default view of the lists, and the form of a reference) */
        SoftwareRuleBrief: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The path of the rule */
            url: string;
            /** @description The display name */
            display: string;
            /**
             * Format: int32
             * @description The position of the rule among the software rules, from 1 (checked first)
             */
            priority: number;
            /** @description The conformance level of the matching devices */
            level: components["schemas"]["ConformanceLevel"] | null;
            /** @description The group the rule applies to (null for all the devices) */
            targetGroup: components["schemas"]["GroupBrief"] | null;
            /** @description The driver of the devices (null for any) */
            driver: components["schemas"]["DeviceDriverBrief"] | null;
            /** @description The family of the devices (empty for any) */
            family: string | null;
            /** @description Whether the family is a regular expression */
            familyRegExp: boolean;
            /** @description The software version of the devices (empty for any) */
            softwareVersion: string | null;
            /** @description Whether the software version is a regular expression */
            softwareVersionRegExp: boolean;
            /** @description The part number of a module of the devices (empty for any) */
            partNumber: string | null;
            /** @description Whether the part number is a regular expression */
            partNumberRegExp: boolean;
        };
        /**
         * @description The references of a representation which can be expanded (dotted paths for the nested ones)
         * @enum {string}
         */
        SoftwareRuleExpand: "targetGroup" | "driver";
        /** @description JSON merge patch (RFC 7396) of SoftwareRuleRequest: the properties to change only; null clears an optional one, a list is replaced as a whole */
        SoftwareRulePatch: {
            /**
             * Format: int32
             * @description The position of the rule among the software rules, from 1 (clamped to the number of rules): the rule is moved there and the other rules shift. Absent: the last position for a new rule, the current one for an existing rule
             */
            priority?: number | null;
            /** @description The conformance level of the matching devices: GOLD, SILVER or BRONZE */
            level?: components["schemas"]["ConformanceLevel"];
            /** @description The ID of the group the rule applies to (null: all the devices) */
            targetGroup?: components["schemas"]["RefId"] | null;
            /** @description The name of the driver of the devices (null: any) */
            driver?: components["schemas"]["DriverRef"] | null;
            /** @description The family of the devices (null: any) */
            family?: string | null;
            /** @description Whether the family is a regular expression */
            familyRegExp?: boolean | null;
            /** @description The software version of the devices (null: any) */
            softwareVersion?: string | null;
            /** @description Whether the software version is a regular expression */
            softwareVersionRegExp?: boolean | null;
            /** @description The part number of a module of the devices (null: any) */
            partNumber?: string | null;
            /** @description Whether the part number is a regular expression */
            partNumberRegExp?: boolean | null;
        };
        /** @description Definition of a software compliance rule */
        SoftwareRuleRequest: {
            /**
             * Format: int32
             * @description The position of the rule among the software rules, from 1 (clamped to the number of rules): the rule is moved there and the other rules shift. Absent: the last position for a new rule, the current one for an existing rule
             */
            priority?: number | null;
            /** @description The conformance level of the matching devices: GOLD, SILVER or BRONZE */
            level: components["schemas"]["ConformanceLevel"];
            /** @description The ID of the group the rule applies to (null: all the devices) */
            targetGroup?: components["schemas"]["RefId"] | null;
            /** @description The name of the driver of the devices (null: any) */
            driver?: components["schemas"]["DriverRef"] | null;
            /** @description The family of the devices (null: any) */
            family?: string | null;
            /**
             * @description Whether the family is a regular expression
             * @default false
             */
            familyRegExp?: boolean | null;
            /** @description The software version of the devices (null: any) */
            softwareVersion?: string | null;
            /**
             * @description Whether the software version is a regular expression
             * @default false
             */
            softwareVersionRegExp?: boolean | null;
            /** @description The part number of a module of the devices (null: any) */
            partNumber?: string | null;
            /**
             * @description Whether the part number is a regular expression
             * @default false
             */
            partNumberRegExp?: boolean | null;
        };
        /** @description Software version with its number of devices */
        SoftwareVersion: {
            /** @description The software version */
            version: string | null;
            /**
             * Format: int64
             * @description The number of devices running it
             */
            deviceCount: number;
        };
        /**
         * @description How the SSH host key of a device is verified:
         *     - `TRUST_ANY`: any key (no verification)
         *     - `TRUST_KNOWN`: the known keys only (the first key is learned when none is known)
         * @enum {string}
         */
        SshHostKeyVerification: "TRUST_ANY" | "TRUST_KNOWN";
        /** @description Counts of objects, by field values and/or by time bucket */
        Stats: {
            /**
             * Format: int64
             * @description The number of matching objects (an object can be counted in several rows when grouped by a multivalued field, like the groups or the tags of a device)
             */
            count: number | null;
            /** @description The grouped fields */
            groupBy: string[];
            /**
             * @description The size of the time buckets (null without time buckets)
             * @enum {string|null}
             */
            interval: "hour" | "day" | "week" | "month" | null;
            /** @description The date field of the time buckets */
            on: string | null;
            /**
             * Format: date-time
             * @description The start of the range (included)
             */
            from: Date | null;
            /**
             * Format: date-time
             * @description The end of the range (excluded)
             */
            to: Date | null;
            /** @description The time zone of the buckets */
            timeZone: string | null;
            /** @description The rows: start (with time buckets), the value of each grouped field (a reference for a reference field) and count */
            results: components["schemas"]["StatsRow"][];
        };
        /** @description Number of objects for a time bucket and/or the values of the grouped fields: a property per grouped field (groupBy), with its value (null: none) or, for a reference field, a reference (id, url, display) */
        StatsRow: {
            /**
             * Format: date-time
             * @description The start of the time bucket (with an interval only)
             */
            start?: Date;
            /**
             * Format: int64
             * @description The number of objects
             */
            count: number;
        } & {
            [key: string]: unknown;
        };
        /** @description General information about the Netshot server */
        SystemInfo: {
            /** @description The version of Netshot */
            version: string;
            /**
             * Format: date-time
             * @description The current time of the server
             */
            serverTime: Date;
            /**
             * Format: int32
             * @description The number of seconds of inactivity after which a user session expires
             */
            sessionMaxIdleTime: number;
        };
        /** @description Task */
        Task: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The path of the task */
            url: string;
            /** @description The display name (the description of the type and the target) */
            display: string;
            /**
             * Format: int64
             * @description The revision, incremented on each change (the ETag)
             */
            revision: number;
            /** @description The type (TAKE_SNAPSHOT, RUN_DEVICE_SCRIPT...) */
            type: components["schemas"]["TaskType"];
            /** @description The status */
            status: components["schemas"]["TaskStatus"];
            /** @description The description of the type */
            description: string;
            /** @description The description of the target */
            target: string | null;
            /** @description The user who created the task */
            creator: string | null;
            /** @description The comments */
            comments: string | null;
            /** @description The target device (of a device task) */
            device: components["schemas"]["DeviceBrief"] | null;
            /** @description The target group (of a group task) */
            group: components["schemas"]["GroupBrief"] | null;
            /** @description The parent task (of a per-device child of a group task) */
            parentTask: components["schemas"]["TaskBrief"] | null;
            /**
             * Format: int32
             * @description The position among the children of the parent task
             */
            childOrder: number;
            /**
             * Format: int32
             * @description The priority (1 to 9)
             */
            priority: number;
            /** @description The type of schedule */
            scheduleType: components["schemas"]["TaskScheduleType"] | null;
            /**
             * Format: int32
             * @description The factor of the schedule (every n days...)
             */
            scheduleFactor: number | null;
            /**
             * Format: date-time
             * @description The reference date of the schedule
             */
            scheduleReference: Date | null;
            /**
             * Format: date-time
             * @description The date of the next execution (null for as soon as possible)
             */
            nextExecutionDate: Date | null;
            /** @description Whether the task is repeated */
            repeating: boolean;
            /** @description How the child tasks run */
            scheduleMode: components["schemas"]["TaskScheduleMode"];
            /** @description Whether the sequential child tasks stop on the first failure */
            stopOnFailure: boolean;
            /**
             * Format: date-time
             * @description The creation date
             */
            creationDate: Date | null;
            /**
             * Format: date-time
             * @description The date of the last change
             */
            changeDate: Date | null;
            /**
             * Format: date-time
             * @description The date of the (last) execution
             */
            executionDate: Date | null;
            /** @description The cluster member running the task */
            runnerId: string | null;
            /** @description Whether the debug log is kept */
            debugEnabled: boolean;
            /** @description Whether the cancellation was requested while the task runs */
            cancelRequested: boolean;
            /** @description The log of the last run */
            log: string | null;
            /** @description Parameters of the type of task */
            parameters: {
                [key: string]: unknown;
            };
        };
        /** @description Brief view of Task (the default view of the lists, and the form of a reference) */
        TaskBrief: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The path of the task */
            url: string;
            /** @description The display name (the description of the type and the target) */
            display: string;
            /** @description The type (TAKE_SNAPSHOT, RUN_DEVICE_SCRIPT...) */
            type: components["schemas"]["TaskType"];
            /** @description The status */
            status: components["schemas"]["TaskStatus"];
            /**
             * Format: date-time
             * @description The creation date
             */
            creationDate: Date | null;
            /**
             * Format: date-time
             * @description The date of the (last) execution
             */
            executionDate: Date | null;
        };
        /**
         * @description The references of a representation which can be expanded (dotted paths for the nested ones)
         * @enum {string}
         */
        TaskExpand: "device" | "device.mgmtDomain" | "device.driver" | "device.accesses.globalCredentialSet" | "device.accesses.globalCredentialSet.mgmtDomain" | "device.accesses.globalCredentialSet.usernameVault.vaultInstance" | "device.accesses.globalCredentialSet.passwordVault.vaultInstance" | "device.accesses.globalCredentialSet.superPasswordVault.vaultInstance" | "device.accesses.globalCredentialSet.privateKeyVault.vaultInstance" | "device.accesses.globalCredentialSet.communityVault.vaultInstance" | "device.accesses.globalCredentialSet.authKeyVault.vaultInstance" | "device.accesses.globalCredentialSet.privKeyVault.vaultInstance" | "device.accesses.specificCredentialSet.mgmtDomain" | "device.accesses.specificCredentialSet.usernameVault.vaultInstance" | "device.accesses.specificCredentialSet.passwordVault.vaultInstance" | "device.accesses.specificCredentialSet.superPasswordVault.vaultInstance" | "device.accesses.specificCredentialSet.privateKeyVault.vaultInstance" | "device.accesses.specificCredentialSet.communityVault.vaultInstance" | "device.accesses.specificCredentialSet.authKeyVault.vaultInstance" | "device.accesses.specificCredentialSet.privKeyVault.vaultInstance" | "device.ownerGroups" | "group" | "parentTask";
        /** @description Task to create */
        TaskRequest: {
            /** @description The type of task (see the type of a task; DISCOVER_DEVICE_TYPE can't be created) */
            type: components["schemas"]["TaskType"];
            /** @description The target device, for a task on a device */
            device?: components["schemas"]["RefId"] | null;
            /** @description The target group, for a task on a group */
            group?: components["schemas"]["RefId"] | null;
            /** @description The ordered devices to work on, for a task on a group, instead of a group */
            deviceList?: components["schemas"]["RefId"][] | null;
            /**
             * @description The parameters of the type of task (an unknown one, or one of another type, is refused):
             *     - `runDiagnostics`: boolean, whether to run the diagnostics afterwards (by default: true after a snapshot, false after a script); `TAKE_SNAPSHOT`, `RUN_DEVICE_SCRIPT`, `TAKE_GROUP_SNAPSHOT`, `RUN_DEVICE_GROUP_SCRIPT`
             *     - `checkCompliance`: boolean, whether to check the compliance afterwards (by default: false after a script, true otherwise); `TAKE_SNAPSHOT`, `RUN_DIAGNOSTICS`, `RUN_DEVICE_SCRIPT`, `TAKE_GROUP_SNAPSHOT`, `RUN_GROUP_DIAGNOSTICS`, `RUN_DEVICE_GROUP_SCRIPT`
             *     - `runSnapshot`: boolean, whether to take a snapshot after the script (false by default); `RUN_DEVICE_SCRIPT`, `RUN_DEVICE_GROUP_SCRIPT`
             *     - `limitToOutofdateDeviceHours`: integer, only the devices not captured for this number of hours (-1 by default: all of them); `TAKE_GROUP_SNAPSHOT`
             *     - `script`: string, the code of the script; `RUN_DEVICE_SCRIPT`, `RUN_DEVICE_GROUP_SCRIPT`
             *     - `driver`: string, the name of the driver the script is written for; `RUN_DEVICE_SCRIPT`, `RUN_DEVICE_GROUP_SCRIPT`
             *     - `userInputValues`: object, the value (string) of each user input of the script; `RUN_DEVICE_SCRIPT`, `RUN_DEVICE_GROUP_SCRIPT`
             *     - `secretInputs`: object, the location of each secret input read from a Vault instance: {vaultInstance, path}; `RUN_DEVICE_SCRIPT`, `RUN_DEVICE_GROUP_SCRIPT`
             *     - `domainId`: integer, the ID of the domain of the new devices; `SCAN_SUBNETS`
             *     - `subnets`: list of strings, the subnets to scan (address/length, from /22 to /32 in IPv4, from /118 to /128 in IPv6); `SCAN_SUBNETS`
             *     - `days`: integer, the age in days of the tasks to delete, at least 2 (90 by default); `PURGE_DATABASE`
             *     - `configDays`: integer, the age in days of the configurations to delete, more than 3 and than configKeepDays (-1 by default: none); `PURGE_DATABASE`
             *     - `configSize`: integer, only the configurations bigger than this size in kB (0 by default: any); `PURGE_DATABASE`
             *     - `configKeepDays`: integer, keeps a configuration every this number of days (0 by default: none); `PURGE_DATABASE`
             *     - `moduleDays`: integer, the age in days of the removed modules to delete, at least 3 (-1 by default: none); `PURGE_DATABASE`
             *     - `removeOrphanFiles`: boolean, whether to delete the files which no configuration refers to (false by default); `PURGE_DATABASE`
             */
            parameters?: {
                [key: string]: unknown;
            } | null;
            /** @description The comments */
            comments?: string | null;
            /**
             * @description The type of schedule
             * @default ASAP
             */
            scheduleType?: components["schemas"]["TaskScheduleType"] | null;
            /**
             * Format: date-time
             * @description The reference date of the schedule: when to run the task (AT, required, at least one minute from now), or when its recurrence starts
             */
            scheduleReference?: Date | null;
            /**
             * Format: int32
             * @description The factor of the recurrence (2 with DAILY: every other day)
             * @default 1
             */
            scheduleFactor?: number | null;
            /**
             * Format: int32
             * @description The priority, from 1 to 9 (more is better)
             * @default 5
             */
            priority?: number | null;
            /**
             * @description Whether to record a debug log of the execution
             * @default false
             */
            debugEnabled?: boolean | null;
            /**
             * @description How the tasks of the devices of a group are run
             * @default PARALLEL
             */
            scheduleMode?: components["schemas"]["TaskScheduleMode"] | null;
            /**
             * @description Whether to stop running the tasks of the devices of a group after a failure (sequential mode only)
             * @default false
             */
            stopOnFailure?: boolean | null;
        };
        /**
         * @description How the device tasks of a group task run:
         *     - `PARALLEL`: at the same time (as far as there are threads)
         *     - `SEQUENTIAL`: one after the other
         * @enum {string}
         */
        TaskScheduleMode: "PARALLEL" | "SEQUENTIAL";
        /**
         * @description When a task runs:
         *     - `ASAP`: as soon as possible, once
         *     - `AT`: once, at the reference date
         *     - `HOURLY`: every N hours from the reference date (N: the schedule factor)
         *     - `DAILY`: every N days
         *     - `WEEKLY`: every N weeks
         *     - `MONTHLY`: every N months
         * @enum {string}
         */
        TaskScheduleType: "ASAP" | "AT" | "DAILY" | "MONTHLY" | "WEEKLY" | "HOURLY";
        /**
         * @description Status of a task:
         *     - `NEW`: created, not scheduled yet
         *     - `SCHEDULED`: planned, its date has not come yet
         *     - `WAITING`: its date has come, it waits for a thread or for a server to run it
         *     - `RUNNING`: being executed
         *     - `SUCCESS`: finished without error
         *     - `FAILURE`: finished with an error (see its log)
         *     - `CANCELLED`: cancelled before its end
         *     - `DELAYED`: not used anymore
         * @enum {string}
         */
        TaskStatus: "CANCELLED" | "FAILURE" | "NEW" | "RUNNING" | "SCHEDULED" | "SUCCESS" | "WAITING" | "DELAYED";
        /**
         * @description Type of task:
         *     - `TAKE_SNAPSHOT`: captures the configuration of a device
         *     - `RUN_DIAGNOSTICS`: runs the diagnostics of a device
         *     - `CHECK_COMPLIANCE`: checks the compliance of a device
         *     - `RUN_DEVICE_SCRIPT`: runs a script on a device
         *     - `DISCOVER_DEVICE_TYPE`: finds the driver of a new device (created by the server only)
         *     - `SCAN_SUBNETS`: scans subnets for new devices
         *     - `PURGE_DATABASE`: deletes old data
         *     - `TAKE_GROUP_SNAPSHOT`: captures the configuration of the devices of a group or list
         *     - `CHECK_GROUP_COMPLIANCE`: checks the configuration compliance of the devices of a group or list
         *     - `CHECK_GROUP_SOFTWARE`: checks the software and hardware compliance of the devices of a group or list
         *     - `RUN_GROUP_DIAGNOSTICS`: runs the diagnostics of the devices of a group or list
         *     - `RUN_DEVICE_GROUP_SCRIPT`: runs a script on the devices of a group or list
         * @enum {string}
         */
        TaskType: "TAKE_SNAPSHOT" | "RUN_DIAGNOSTICS" | "CHECK_COMPLIANCE" | "RUN_DEVICE_SCRIPT" | "DISCOVER_DEVICE_TYPE" | "SCAN_SUBNETS" | "PURGE_DATABASE" | "TAKE_GROUP_SNAPSHOT" | "CHECK_GROUP_COMPLIANCE" | "CHECK_GROUP_SOFTWARE" | "RUN_GROUP_DIAGNOSTICS" | "RUN_DEVICE_GROUP_SCRIPT";
        /** @description Compliance rule matching a text */
        TextRule: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The path of the rule */
            url: string;
            /** @description The display name */
            display: string;
            /**
             * Format: int64
             * @description The revision, incremented on each change (the ETag)
             */
            revision: number;
            /**
             * Format: date-time
             * @description The date of the last change
             */
            changeDate: Date | null;
            /**
             * @description The kind of rule (enum property replaced by openapi-typescript)
             * @enum {string}
             */
            type: "TEXT";
            /** @description The name */
            name: string;
            /** @description Whether the rule is checked */
            enabled: boolean;
            /** @description The policy of the rule */
            policy: components["schemas"]["PolicyBrief"];
            /** @description The field to match the text in */
            field: string | null;
            /** @description The context (the blocks of the field to look in, as a regular expression) */
            context: string | null;
            /** @description The text to look for */
            text: string | null;
            /** @description Whether the text is a regular expression */
            regExp: boolean;
            /** @description Whether the result is inverted */
            invert: boolean;
            /** @description Whether one block of the context matching is enough */
            anyBlock: boolean;
            /** @description Whether the text must match all the content (instead of a part) */
            matchAll: boolean;
            /** @description Whether the white spaces of the field are normalized first */
            normalize: boolean;
            /** @description The driver the rule applies to (null for any) */
            driver: components["schemas"]["DeviceDriverBrief"] | null;
        };
        /** @description Brief view of TextRule (the default view of the lists, and the form of a reference) */
        TextRuleBrief: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The path of the rule */
            url: string;
            /** @description The display name */
            display: string;
            /**
             * @description The kind of rule (enum property replaced by openapi-typescript)
             * @enum {string}
             */
            type: "TEXT";
            /** @description The name */
            name: string;
            /** @description Whether the rule is checked */
            enabled: boolean;
        };
        /** @description JSON merge patch (RFC 7396) of TextRuleRequest: the properties to change only; null clears an optional one, a list is replaced as a whole */
        TextRulePatch: {
            /**
             * @description The type
             * @enum {string}
             */
            type?: "TEXT";
            /** @description The name */
            name?: string;
            /** @description Whether the rule is checked */
            enabled?: boolean | null;
            /** @description The ID of the policy (required to create a rule; it can't change) */
            policy?: components["schemas"]["RefId"] | null;
            /** @description The field to match the text in */
            field?: string | null;
            /** @description The context (the blocks of the field to look in, as a regular expression) */
            context?: string | null;
            /** @description The text to look for */
            text?: string | null;
            /** @description Whether the text is a regular expression */
            regExp?: boolean | null;
            /** @description Whether to invert the result */
            invert?: boolean | null;
            /** @description Whether one block of the context matching is enough */
            anyBlock?: boolean | null;
            /** @description Whether the text must match all the content */
            matchAll?: boolean | null;
            /** @description Whether to normalize the white spaces of the field first */
            normalize?: boolean | null;
            /** @description The name of the driver the rule applies to (null: any) */
            driver?: components["schemas"]["DriverRef"] | null;
        };
        /** @description Definition of a text compliance rule */
        TextRuleRequest: {
            /**
             * @description The type (enum property replaced by openapi-typescript)
             * @enum {string}
             */
            type: "TEXT";
            /** @description The name */
            name: string;
            /**
             * @description Whether the rule is checked
             * @default false
             */
            enabled?: boolean | null;
            /** @description The ID of the policy (required to create a rule; it can't change) */
            policy?: components["schemas"]["RefId"] | null;
            /** @description The field to match the text in */
            field?: string | null;
            /** @description The context (the blocks of the field to look in, as a regular expression) */
            context?: string | null;
            /** @description The text to look for */
            text?: string | null;
            /**
             * @description Whether the text is a regular expression
             * @default false
             */
            regExp?: boolean | null;
            /**
             * @description Whether to invert the result
             * @default false
             */
            invert?: boolean | null;
            /**
             * @description Whether one block of the context matching is enough
             * @default false
             */
            anyBlock?: boolean | null;
            /**
             * @description Whether the text must match all the content
             * @default false
             */
            matchAll?: boolean | null;
            /**
             * @description Whether to normalize the white spaces of the field first
             * @default false
             */
            normalize?: boolean | null;
            /** @description The name of the driver the rule applies to (null: any) */
            driver?: components["schemas"]["DriverRef"] | null;
        };
        /** @description Netshot user */
        User: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The path of the user */
            url: string;
            /** @description The user name */
            display: string;
            /**
             * Format: int64
             * @description The revision, incremented on each change (the ETag)
             */
            revision: number;
            /**
             * Format: date-time
             * @description The date of the last change
             */
            changeDate: Date | null;
            /** @description The user name */
            username: string;
            /** @description Whether the user is a local one */
            local: boolean;
            /**
             * Format: int32
             * @description The permission level (10 read-only, 50 operator, 100 read-write, 500 execute-read-write, 1000 admin)
             */
            level: number;
            /** @description The name of the highest role the level gives */
            role: string | null;
            /** @description Whether the user has a password (local users only) */
            hasPassword: boolean;
            /**
             * Format: date-time
             * @description When the password was last changed (null for a user without password)
             */
            lastPasswordChangeDate: Date | null;
        };
        /** @description Brief view of User (the default view of the lists, and the form of a reference) */
        UserBrief: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The path of the user */
            url: string;
            /** @description The user name */
            display: string;
            /** @description The user name */
            username: string;
            /** @description Whether the user is a local one */
            local: boolean;
            /**
             * Format: int32
             * @description The permission level (10 read-only, 50 operator, 100 read-write, 500 execute-read-write, 1000 admin)
             */
            level: number;
        };
        /** @description User input of a command script */
        UserInputDefinition: {
            /** @description The name of the input */
            name: string;
            /** @description The type of value */
            type: components["schemas"]["DriverValueType"];
            /** @description The label shown to the user */
            label: string | null;
            /** @description The description */
            description: string | null;
            /** @description The valid choices restricting a text input, or null */
            choices: string[] | null;
            /** @description The default value, as a raw string */
            defaultValue: string | null;
            /** @description Whether the input can be left without value */
            optional: boolean;
            /** @description Whether the value is a secret (a text input): stored encrypted, erased when the task ends, and never returned; it may be read from a Vault instance instead */
            secret: boolean;
        };
        /** @description JSON merge patch (RFC 7396) of UserRequest: the properties to change only; null clears an optional one, a list is replaced as a whole */
        UserPatch: {
            /** @description The user name */
            username?: string;
            /** @description Whether the user is a local one (authenticated by its password) or a remote one */
            local?: boolean;
            /**
             * Format: int32
             * @description The permission level (10 read-only, 50 operator, 100 read-write, 500 execute-read-write, 1000 admin)
             */
            level?: number;
            /**
             * Format: password
             * @description Write-only secret: absent leaves the stored value unchanged, null clears it
             */
            password?: string | null;
        };
        /** @description Definition of a Netshot user */
        UserRequest: {
            /** @description The user name */
            username: string;
            /** @description Whether the user is a local one (authenticated by its password) or a remote one */
            local: boolean;
            /**
             * Format: int32
             * @description The permission level (10 read-only, 50 operator, 100 read-write, 500 execute-read-write, 1000 admin)
             */
            level: number;
            /**
             * Format: password
             * @description Write-only secret: absent leaves the stored value unchanged, null clears it
             */
            password?: string | null;
        };
        /**
         * @description How Netshot authenticates to a Vault instance:
         *     - `APPROLE`: AppRole (role ID and secret ID)
         *     - `JWT`: JWT of an identity provider (client credentials)
         * @enum {string}
         */
        VaultAuthMethod: "APPROLE" | "JWT";
        /** @description Outcome of a test of the connection to a Vault server */
        VaultConnectionTest: {
            /** @description Whether Netshot could log in */
            success: boolean;
            /** @description Why it couldn't, or null on success */
            message: string | null;
        };
        /** @description Vault instance, an external secret store (secrets are never returned) */
        VaultInstance: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The path of the Vault instance */
            url: string;
            /** @description The name */
            display: string;
            /**
             * Format: int64
             * @description The revision, incremented on each change (the ETag)
             */
            revision: number;
            /**
             * Format: date-time
             * @description The date of the last change
             */
            changeDate: Date | null;
            /** @description The name */
            name: string;
            /**
             * @description The type of Vault instance (HASHICORP_KV2)
             * @enum {string}
             */
            type: "HASHICORP_KV2";
            /** @description The base URL of the server (null, as the other settings, in a reference to an instance the user can't see) */
            baseUrl: string | null;
            /** @description The namespace (Vault Enterprise) */
            namespace: string | null;
            /** @description How the HTTPS certificate of the server is trusted */
            httpsCaTrustMode: components["schemas"]["HttpsCaTrustMode"] | null;
            /** @description The PEM CA certificate trusted in CUSTOM_CA mode */
            httpsCustomCaCertificate: string | null;
            /** @description The mount path of the KV v2 secrets engine */
            kvMountPath: string | null;
            /** @description The authentication method (APPROLE or JWT) */
            authMethod: components["schemas"]["VaultAuthMethod"] | null;
            /** @description The mount path of the AppRole authentication */
            appRoleMountPath: string | null;
            /** @description The AppRole role ID */
            appRoleId: string | null;
            /** @description Whether an AppRole secret ID is set (the secret is never returned) */
            hasAppRoleSecretId: boolean;
            /** @description The mount path of the JWT authentication */
            jwtMountPath: string | null;
            /** @description The token endpoint of the identity provider issuing the JWT */
            jwtIdpTokenEndpoint: string | null;
            /** @description The client ID at the identity provider */
            jwtClientId: string | null;
            /** @description Whether a client secret is set (the secret is never returned) */
            hasJwtClientSecret: boolean;
            /** @description The Vault role to log in with */
            jwtVaultRole: string | null;
            /** @description The scope to request */
            jwtScope: string | null;
            /** @description Whether the users who are not administrators can use the instance to declare secrets on the devices (credentials specific to a device); they only see these instances */
            nonAdminUse: boolean;
        };
        /** @description Brief view of VaultInstance (the default view of the lists, and the form of a reference) */
        VaultInstanceBrief: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The path of the Vault instance */
            url: string;
            /** @description The name */
            display: string;
            /** @description The name */
            name: string;
            /**
             * @description The type of Vault instance (HASHICORP_KV2)
             * @enum {string}
             */
            type: "HASHICORP_KV2";
        };
        /** @description JSON merge patch (RFC 7396) of VaultInstanceRequest: the properties to change only; null clears an optional one, a list is replaced as a whole */
        VaultInstancePatch: {
            /** @description The name */
            name?: string;
            /**
             * @description The type of Vault instance (HASHICORP_KV2)
             * @enum {string}
             */
            type?: "HASHICORP_KV2";
            /** @description The base URL of the server (http or https) */
            baseUrl?: string;
            /** @description The namespace (Vault Enterprise) */
            namespace?: string | null;
            /** @description How the HTTPS certificate of the server is trusted */
            httpsCaTrustMode?: components["schemas"]["HttpsCaTrustMode"] | null;
            /** @description The PEM CA certificate trusted in CUSTOM_CA mode */
            httpsCustomCaCertificate?: string | null;
            /** @description The mount path of the KV v2 secrets engine */
            kvMountPath?: string | null;
            /** @description The authentication method */
            authMethod?: components["schemas"]["VaultAuthMethod"];
            /** @description The mount path of the AppRole authentication */
            appRoleMountPath?: string | null;
            /** @description The AppRole role ID (required with APPROLE) */
            appRoleId?: string | null;
            /**
             * Format: password
             * @description Write-only secret: absent leaves the stored value unchanged, null clears it
             */
            appRoleSecretId?: string | null;
            /** @description The mount path of the JWT authentication */
            jwtMountPath?: string | null;
            /** @description The token endpoint of the identity provider (required with JWT) */
            jwtIdpTokenEndpoint?: string | null;
            /** @description The client ID at the identity provider (required with JWT) */
            jwtClientId?: string | null;
            /**
             * Format: password
             * @description Write-only secret: absent leaves the stored value unchanged, null clears it
             */
            jwtClientSecret?: string | null;
            /** @description The Vault role to log in with (required with JWT) */
            jwtVaultRole?: string | null;
            /** @description The scope to request */
            jwtScope?: string | null;
            /** @description Whether the users who are not administrators can use the instance to declare secrets on the devices (credentials specific to a device) */
            nonAdminUse?: boolean | null;
        };
        /** @description Definition of a Vault instance */
        VaultInstanceRequest: {
            /** @description The name */
            name: string;
            /**
             * @description The type of Vault instance (HASHICORP_KV2)
             * @enum {string}
             */
            type: "HASHICORP_KV2";
            /** @description The base URL of the server (http or https) */
            baseUrl: string;
            /** @description The namespace (Vault Enterprise) */
            namespace?: string | null;
            /**
             * @description How the HTTPS certificate of the server is trusted
             * @default SYSTEM_TRUSTSTORE
             */
            httpsCaTrustMode?: components["schemas"]["HttpsCaTrustMode"] | null;
            /** @description The PEM CA certificate trusted in CUSTOM_CA mode */
            httpsCustomCaCertificate?: string | null;
            /**
             * @description The mount path of the KV v2 secrets engine
             * @default secret
             */
            kvMountPath?: string | null;
            /** @description The authentication method */
            authMethod: components["schemas"]["VaultAuthMethod"];
            /**
             * @description The mount path of the AppRole authentication
             * @default approle
             */
            appRoleMountPath?: string | null;
            /** @description The AppRole role ID (required with APPROLE) */
            appRoleId?: string | null;
            /**
             * Format: password
             * @description Write-only secret: absent leaves the stored value unchanged, null clears it
             */
            appRoleSecretId?: string | null;
            /**
             * @description The mount path of the JWT authentication
             * @default jwt
             */
            jwtMountPath?: string | null;
            /** @description The token endpoint of the identity provider (required with JWT) */
            jwtIdpTokenEndpoint?: string | null;
            /** @description The client ID at the identity provider (required with JWT) */
            jwtClientId?: string | null;
            /**
             * Format: password
             * @description Write-only secret: absent leaves the stored value unchanged, null clears it
             */
            jwtClientSecret?: string | null;
            /** @description The Vault role to log in with (required with JWT) */
            jwtVaultRole?: string | null;
            /** @description The scope to request */
            jwtScope?: string | null;
            /**
             * @description Whether the users who are not administrators can use the instance to declare secrets on the devices (credentials specific to a device)
             * @default false
             */
            nonAdminUse?: boolean | null;
        };
        /** @description Location of a secret in a Vault instance */
        VaultSecret: {
            /** @description The Vault instance */
            vaultInstance: components["schemas"]["VaultInstanceBrief"];
            /** @description The path and key of the secret in the Vault instance */
            path: string;
        };
        /** @description Location of a secret in a Vault instance */
        VaultSecretRequest: {
            /** @description The Vault instance (its ID, or an object with its ID) */
            vaultInstance: components["schemas"]["RefId"];
            /** @description The path and key of the secret in the Vault instance (app/creds/password) */
            path: string;
        };
        /** @description Hook calling a URL */
        WebHook: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The path of the hook */
            url: string;
            /** @description The name */
            display: string;
            /**
             * Format: int64
             * @description The revision, incremented on each change (the ETag)
             */
            revision: number;
            /**
             * Format: date-time
             * @description The date of the last change
             */
            changeDate: Date | null;
            /**
             * @description The kind of hook (enum property replaced by openapi-typescript)
             * @enum {string}
             */
            type: "WEB";
            /** @description The name */
            name: string;
            /** @description Whether the hook is enabled */
            enabled: boolean;
            /** @description The events which trigger the hook */
            triggers: components["schemas"]["HookTrigger"][];
            /** @description The way the payload is posted */
            action: components["schemas"]["WebHookAction"] | null;
            /** @description The URL called (HTTP or HTTPS); it is returned as it is stored, so it should not carry credentials */
            targetUrl: string | null;
            /** @description How the certificate of the target is trusted */
            httpsCaTrustMode: components["schemas"]["HttpsCaTrustMode"] | null;
            /** @description The PEM trust anchors, for the CUSTOM_CA trust mode */
            httpsCustomCaCertificate: string | null;
        };
        /**
         * @description What a web hook sends:
         *     - `POST_JSON`: a POST request with a JSON body
         *     - `POST_XML`: a POST request with an XML body
         *     - `POST_YAML`: a POST request with a YAML body
         * @enum {string}
         */
        WebHookAction: "POST_XML" | "POST_JSON" | "POST_YAML";
        /** @description Brief view of WebHook (the default view of the lists, and the form of a reference) */
        WebHookBrief: {
            /**
             * Format: int64
             * @description The ID
             */
            id: number;
            /** @description The path of the hook */
            url: string;
            /** @description The name */
            display: string;
            /**
             * @description The kind of hook (enum property replaced by openapi-typescript)
             * @enum {string}
             */
            type: "WEB";
            /** @description The name */
            name: string;
            /** @description Whether the hook is enabled */
            enabled: boolean;
            /** @description The URL called (HTTP or HTTPS); it is returned as it is stored, so it should not carry credentials */
            targetUrl: string | null;
        };
        /** @description JSON merge patch (RFC 7396) of WebHookRequest: the properties to change only; null clears an optional one, a list is replaced as a whole */
        WebHookPatch: {
            /**
             * @description The type
             * @enum {string}
             */
            type?: "WEB";
            /** @description The name (unique) */
            name?: string;
            /** @description Whether the hook is enabled */
            enabled?: boolean | null;
            /** @description The events which trigger the hook (null: none) */
            triggers?: components["schemas"]["HookTrigger"][] | null;
            /** @description The way the payload is posted */
            action?: components["schemas"]["WebHookAction"];
            /** @description The URL called (HTTP or HTTPS) */
            targetUrl?: string;
            /** @description How the certificate of the target is trusted */
            httpsCaTrustMode?: components["schemas"]["HttpsCaTrustMode"] | null;
            /** @description The PEM trust anchors, required for the CUSTOM_CA trust mode */
            httpsCustomCaCertificate?: string | null;
        };
        /** @description Definition of a hook calling a URL */
        WebHookRequest: {
            /**
             * @description The type (enum property replaced by openapi-typescript)
             * @enum {string}
             */
            type: "WEB";
            /** @description The name (unique) */
            name: string;
            /**
             * @description Whether the hook is enabled
             * @default true
             */
            enabled?: boolean | null;
            /** @description The events which trigger the hook (null: none) */
            triggers?: components["schemas"]["HookTrigger"][] | null;
            /** @description The way the payload is posted */
            action: components["schemas"]["WebHookAction"];
            /** @description The URL called (HTTP or HTTPS) */
            targetUrl: string;
            /**
             * @description How the certificate of the target is trusted
             * @default SYSTEM_TRUSTSTORE
             */
            httpsCaTrustMode?: components["schemas"]["HttpsCaTrustMode"] | null;
            /** @description The PEM trust anchors, required for the CUSTOM_CA trust mode */
            httpsCustomCaCertificate?: string | null;
        };
    };
    responses: {
        /** @description Invalid request: syntax, parameter, property or validation */
        BadRequest: {
            headers: {
                [name: string]: unknown;
            };
            content: {
                "application/problem+json": components["schemas"]["Problem"];
                "application/problem+xml": components["schemas"]["Problem"];
                "application/yaml": components["schemas"]["Problem"];
            };
        };
        /** @description Authentication required, or failed */
        Unauthorized: {
            headers: {
                "WWW-Authenticate": components["headers"]["WWW-Authenticate"];
                "X-OIDC-AuthorizationEndpoint": components["headers"]["X-OIDC-AuthorizationEndpoint"];
                "X-OIDC-ClientID": components["headers"]["X-OIDC-ClientID"];
                [name: string]: unknown;
            };
            content: {
                "application/problem+json": components["schemas"]["Problem"];
                "application/problem+xml": components["schemas"]["Problem"];
                "application/yaml": components["schemas"]["Problem"];
            };
        };
        /** @description Insufficient permission */
        Forbidden: {
            headers: {
                [name: string]: unknown;
            };
            content: {
                "application/problem+json": components["schemas"]["Problem"];
                "application/problem+xml": components["schemas"]["Problem"];
                "application/yaml": components["schemas"]["Problem"];
            };
        };
        /** @description Unknown object */
        NotFound: {
            headers: {
                [name: string]: unknown;
            };
            content: {
                "application/problem+json": components["schemas"]["Problem"];
                "application/problem+xml": components["schemas"]["Problem"];
                "application/yaml": components["schemas"]["Problem"];
            };
        };
        /** @description Conflict: duplicate, object in use, or change which can't apply in the current state */
        Conflict: {
            headers: {
                [name: string]: unknown;
            };
            content: {
                "application/problem+json": components["schemas"]["Problem"];
                "application/problem+xml": components["schemas"]["Problem"];
                "application/yaml": components["schemas"]["Problem"];
            };
        };
        /** @description The object was changed meanwhile: it isn't at the revision given by If-Match anymore */
        PreconditionFailed: {
            headers: {
                [name: string]: unknown;
            };
            content: {
                "application/problem+json": components["schemas"]["Problem"];
                "application/problem+xml": components["schemas"]["Problem"];
                "application/yaml": components["schemas"]["Problem"];
            };
        };
    };
    parameters: {
        /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
        IfMatch: string;
        /** @description View of the items: brief (the declared schema), or full (all the properties of the object) */
        ListView: "brief" | "full";
        /** @description Position to continue the list from: the cursor of the next link of the previous page (opaque); only the limit and the selection parameters can change from a page to the next one */
        Cursor: string;
        /** @description Number of items of the page (0: all the items); by default, the page size of the server (100 unless configured otherwise) */
        Limit: number;
        /** @description true to count the matching items (in count; not counted by default) */
        Count: boolean;
        /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
        View: "brief" | "full";
        /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
        Fields: string;
        /** @description Properties not to write, even required, comma-separated */
        Omit: string;
        /** @description Size of the time buckets */
        StatsInterval: "hour" | "day" | "week" | "month";
        /** @description Start of the range (included) */
        StatsFrom: string;
        /** @description End of the range (excluded) */
        StatsTo: string;
        /** @description Time zone of the buckets (IANA name, UTC by default) */
        StatsTimeZone: string;
    };
    requestBodies: never;
    headers: {
        /** @description Download or export: attachment, with the name of the file */
        "Content-Disposition": string;
        /** @description The session cookie, to send with the next requests */
        "Set-Cookie": string;
        /** @description The authentication scheme to use (Bearer), for a request without valid authentication */
        "WWW-Authenticate": string;
        /** @description When OpenID Connect is configured: the endpoint of the identity provider to send the user to, to log in */
        "X-OIDC-AuthorizationEndpoint": string;
        /** @description When OpenID Connect is configured: the ID of Netshot as a client of the identity provider */
        "X-OIDC-ClientID": string;
        /** @description For a user of the identity provider: its endpoint to send the user to, to end the session there too */
        "X-OIDC-EndSessionEndpoint": string;
        /** @description Path of the new object (201), or of the task doing the work (202) */
        Location: string;
        /** @description Revision of the object, as a strong ETag ("3"): to give in If-Match to change it only if it is still at it */
        ETag: string;
        /** @description CSV or Excel export with a limit: the next rows (<...cursor=...>; rel="next"), absent on the last rows */
        Link: string;
        /** @description CSV or Excel export with count=true: the number of matching items */
        "X-Total-Count": number;
    };
    pathItems: never;
}
export type $defs = Record<string, never>;
export interface operations {
    listApiTokens: {
        parameters: {
            query?: {
                /** @description Position to continue the list from: the cursor of the next link of the previous page (opaque); only the limit and the selection parameters can change from a page to the next one */
                cursor?: components["parameters"]["Cursor"];
                /** @description Number of items of the page (0: all the items); by default, the page size of the server (100 unless configured otherwise) */
                limit?: components["parameters"]["Limit"];
                /** @description Sort fields, comma-separated, - for a descending order */
                sort?: ("id" | "-id" | "description" | "-description" | "level" | "-level" | "creationDate" | "-creationDate" | "expirationDate" | "-expirationDate")[];
                /** @description Free text search; fields: description */
                q?: string;
                /** @description true to count the matching items (in count; not counted by default) */
                count?: components["parameters"]["Count"];
                /** @description View of the items: brief (the declared schema), or full (all the properties of the object) */
                view?: components["parameters"]["ListView"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description Filter: id equal to */
                id?: number[];
                /** @description Filter: id not equal to */
                id__n?: number[];
                /** @description Filter: id lower than */
                id__lt?: number;
                /** @description Filter: id lower than or equal to */
                id__lte?: number;
                /** @description Filter: id greater than */
                id__gt?: number;
                /** @description Filter: id greater than or equal to */
                id__gte?: number;
                /** @description Filter: description equal to */
                description?: string[];
                /** @description Filter: description not equal to */
                description__n?: string[];
                /** @description Filter: description equal to, ignoring the case */
                description__ie?: string[];
                /** @description Filter: description not equal to, ignoring the case */
                description__nie?: string[];
                /** @description Filter: description contains, ignoring the case */
                description__ic?: string[];
                /** @description Filter: description doesn't contain, ignoring the case */
                description__nic?: string[];
                /** @description Filter: description starts with, ignoring the case */
                description__isw?: string[];
                /** @description Filter: description doesn't start with, ignoring the case */
                description__nisw?: string[];
                /** @description Filter: description ends with, ignoring the case */
                description__iew?: string[];
                /** @description Filter: description doesn't end with, ignoring the case */
                description__niew?: string[];
                /** @description Filter: description matches the (POSIX) regular expression */
                description__regex?: string[];
                /** @description Filter: description matches the (POSIX) regular expression, ignoring the case */
                description__iregex?: string[];
                /** @description Filter: description is empty (null, or an empty string) for true, isn't for false */
                description__empty?: boolean;
                /** @description Filter: level equal to */
                level?: number[];
                /** @description Filter: level not equal to */
                level__n?: number[];
                /** @description Filter: level lower than */
                level__lt?: number;
                /** @description Filter: level lower than or equal to */
                level__lte?: number;
                /** @description Filter: level greater than */
                level__gt?: number;
                /** @description Filter: level greater than or equal to */
                level__gte?: number;
                /** @description Filter: level is empty (null, or an empty string) for true, isn't for false */
                level__empty?: boolean;
                /** @description Filter: creationDate equal to */
                creationDate?: string[];
                /** @description Filter: creationDate not equal to */
                creationDate__n?: string[];
                /** @description Filter: creationDate lower than */
                creationDate__lt?: string;
                /** @description Filter: creationDate lower than or equal to */
                creationDate__lte?: string;
                /** @description Filter: creationDate greater than */
                creationDate__gt?: string;
                /** @description Filter: creationDate greater than or equal to */
                creationDate__gte?: string;
                /** @description Filter: creationDate is empty (null, or an empty string) for true, isn't for false */
                creationDate__empty?: boolean;
                /** @description Filter: expirationDate equal to */
                expirationDate?: string[];
                /** @description Filter: expirationDate not equal to */
                expirationDate__n?: string[];
                /** @description Filter: expirationDate lower than */
                expirationDate__lt?: string;
                /** @description Filter: expirationDate lower than or equal to */
                expirationDate__lte?: string;
                /** @description Filter: expirationDate greater than */
                expirationDate__gt?: string;
                /** @description Filter: expirationDate greater than or equal to */
                expirationDate__gte?: string;
                /** @description Filter: expirationDate is empty (null, or an empty string) for true, isn't for false */
                expirationDate__empty?: boolean;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    Link: components["headers"]["Link"];
                    "X-Total-Count": components["headers"]["X-Total-Count"];
                    "Content-Disposition": components["headers"]["Content-Disposition"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ListResponseApiToken"];
                    "application/xml": components["schemas"]["ListResponseApiToken"];
                    "application/yaml": components["schemas"]["ListResponseApiToken"];
                    "text/csv": string;
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": string;
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
        };
    };
    createApiToken: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["ApiTokenRequest"];
                "application/xml": components["schemas"]["ApiTokenRequest"];
                "application/yaml": components["schemas"]["ApiTokenRequest"];
            };
        };
        responses: {
            /** @description Created (Location: the new object) */
            201: {
                headers: {
                    Location: components["headers"]["Location"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ApiTokenCreated"];
                    "application/xml": components["schemas"]["ApiTokenCreated"];
                    "application/yaml": components["schemas"]["ApiTokenCreated"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            409: components["responses"]["Conflict"];
        };
    };
    getApiToken: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
            };
            header?: never;
            path: {
                /** @description API token ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ApiToken"];
                    "application/xml": components["schemas"]["ApiToken"];
                    "application/yaml": components["schemas"]["ApiToken"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
        };
    };
    deleteApiToken: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                /** @description API token ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description No content */
            204: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
        };
    };
    changePassword: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["PasswordChangeRequest"];
                "application/xml": components["schemas"]["PasswordChangeRequest"];
                "application/yaml": components["schemas"]["PasswordChangeRequest"];
            };
        };
        responses: {
            /** @description No content */
            204: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            409: components["responses"]["Conflict"];
        };
    };
    getMe: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["CurrentUser"];
                    "application/xml": components["schemas"]["CurrentUser"];
                    "application/yaml": components["schemas"]["CurrentUser"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
        };
    };
    getSession: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Session"];
                    "application/xml": components["schemas"]["Session"];
                    "application/yaml": components["schemas"]["Session"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            404: components["responses"]["NotFound"];
        };
    };
    login: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["SessionRequest"];
                "application/xml": components["schemas"]["SessionRequest"];
                "application/yaml": components["schemas"]["SessionRequest"];
            };
        };
        responses: {
            /** @description Created (Location: the new object) */
            201: {
                headers: {
                    Location: components["headers"]["Location"];
                    "Set-Cookie": components["headers"]["Set-Cookie"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Session"];
                    "application/xml": components["schemas"]["Session"];
                    "application/yaml": components["schemas"]["Session"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
        };
    };
    logout: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description No content */
            204: {
                headers: {
                    "X-OIDC-EndSessionEndpoint": components["headers"]["X-OIDC-EndSessionEndpoint"];
                    [name: string]: unknown;
                };
                content?: never;
            };
            400: components["responses"]["BadRequest"];
        };
    };
    getComplianceResultStats: {
        parameters: {
            query?: {
                /** @description Free text search (as in the list) */
                q?: string;
                /** @description Fields to count by (up to two), comma-separated */
                groupBy?: ("device" | "mgmtDomain" | "group" | "rule" | "policy" | "result")[];
                /** @description Size of the time buckets */
                interval?: components["parameters"]["StatsInterval"];
                /** @description Date field of the time buckets */
                on?: "checkDate" | "exemptionExpirationDate";
                /** @description Start of the range (included) */
                from?: components["parameters"]["StatsFrom"];
                /** @description End of the range (excluded) */
                to?: components["parameters"]["StatsTo"];
                /** @description Time zone of the buckets (IANA name, UTC by default) */
                timeZone?: components["parameters"]["StatsTimeZone"];
                /** @description Filter: device equal to */
                device?: number[];
                /** @description Filter: device not equal to */
                device__n?: number[];
                /** @description Filter: device is empty (null, or an empty string) for true, isn't for false */
                device__empty?: boolean;
                /** @description Filter: deviceName equal to */
                deviceName?: string[];
                /** @description Filter: deviceName not equal to */
                deviceName__n?: string[];
                /** @description Filter: deviceName equal to, ignoring the case */
                deviceName__ie?: string[];
                /** @description Filter: deviceName not equal to, ignoring the case */
                deviceName__nie?: string[];
                /** @description Filter: deviceName contains, ignoring the case */
                deviceName__ic?: string[];
                /** @description Filter: deviceName doesn't contain, ignoring the case */
                deviceName__nic?: string[];
                /** @description Filter: deviceName starts with, ignoring the case */
                deviceName__isw?: string[];
                /** @description Filter: deviceName doesn't start with, ignoring the case */
                deviceName__nisw?: string[];
                /** @description Filter: deviceName ends with, ignoring the case */
                deviceName__iew?: string[];
                /** @description Filter: deviceName doesn't end with, ignoring the case */
                deviceName__niew?: string[];
                /** @description Filter: deviceName matches the (POSIX) regular expression */
                deviceName__regex?: string[];
                /** @description Filter: deviceName matches the (POSIX) regular expression, ignoring the case */
                deviceName__iregex?: string[];
                /** @description Filter: deviceName is empty (null, or an empty string) for true, isn't for false */
                deviceName__empty?: boolean;
                /** @description Filter: mgmtDomain equal to */
                mgmtDomain?: number[];
                /** @description Filter: mgmtDomain not equal to */
                mgmtDomain__n?: number[];
                /** @description Filter: mgmtDomain is empty (null, or an empty string) for true, isn't for false */
                mgmtDomain__empty?: boolean;
                /** @description Filter: group equal to */
                group?: number[];
                /** @description Filter: group not equal to */
                group__n?: number[];
                /** @description Filter: rule equal to */
                rule?: number[];
                /** @description Filter: rule not equal to */
                rule__n?: number[];
                /** @description Filter: rule is empty (null, or an empty string) for true, isn't for false */
                rule__empty?: boolean;
                /** @description Filter: ruleName equal to */
                ruleName?: string[];
                /** @description Filter: ruleName not equal to */
                ruleName__n?: string[];
                /** @description Filter: ruleName equal to, ignoring the case */
                ruleName__ie?: string[];
                /** @description Filter: ruleName not equal to, ignoring the case */
                ruleName__nie?: string[];
                /** @description Filter: ruleName contains, ignoring the case */
                ruleName__ic?: string[];
                /** @description Filter: ruleName doesn't contain, ignoring the case */
                ruleName__nic?: string[];
                /** @description Filter: ruleName starts with, ignoring the case */
                ruleName__isw?: string[];
                /** @description Filter: ruleName doesn't start with, ignoring the case */
                ruleName__nisw?: string[];
                /** @description Filter: ruleName ends with, ignoring the case */
                ruleName__iew?: string[];
                /** @description Filter: ruleName doesn't end with, ignoring the case */
                ruleName__niew?: string[];
                /** @description Filter: ruleName matches the (POSIX) regular expression */
                ruleName__regex?: string[];
                /** @description Filter: ruleName matches the (POSIX) regular expression, ignoring the case */
                ruleName__iregex?: string[];
                /** @description Filter: ruleName is empty (null, or an empty string) for true, isn't for false */
                ruleName__empty?: boolean;
                /** @description Filter: policy equal to */
                policy?: number[];
                /** @description Filter: policy not equal to */
                policy__n?: number[];
                /** @description Filter: policy is empty (null, or an empty string) for true, isn't for false */
                policy__empty?: boolean;
                /** @description Filter: policyName equal to */
                policyName?: string[];
                /** @description Filter: policyName not equal to */
                policyName__n?: string[];
                /** @description Filter: policyName equal to, ignoring the case */
                policyName__ie?: string[];
                /** @description Filter: policyName not equal to, ignoring the case */
                policyName__nie?: string[];
                /** @description Filter: policyName contains, ignoring the case */
                policyName__ic?: string[];
                /** @description Filter: policyName doesn't contain, ignoring the case */
                policyName__nic?: string[];
                /** @description Filter: policyName starts with, ignoring the case */
                policyName__isw?: string[];
                /** @description Filter: policyName doesn't start with, ignoring the case */
                policyName__nisw?: string[];
                /** @description Filter: policyName ends with, ignoring the case */
                policyName__iew?: string[];
                /** @description Filter: policyName doesn't end with, ignoring the case */
                policyName__niew?: string[];
                /** @description Filter: policyName matches the (POSIX) regular expression */
                policyName__regex?: string[];
                /** @description Filter: policyName matches the (POSIX) regular expression, ignoring the case */
                policyName__iregex?: string[];
                /** @description Filter: policyName is empty (null, or an empty string) for true, isn't for false */
                policyName__empty?: boolean;
                /** @description Filter: result equal to */
                result?: ("CONFORMING" | "EXEMPTED" | "INVALIDRULE" | "DISABLED" | "NONCONFORMING" | "NOTAPPLICABLE")[];
                /** @description Filter: result not equal to */
                result__n?: ("CONFORMING" | "EXEMPTED" | "INVALIDRULE" | "DISABLED" | "NONCONFORMING" | "NOTAPPLICABLE")[];
                /** @description Filter: result is empty (null, or an empty string) for true, isn't for false */
                result__empty?: boolean;
                /** @description Filter: checkDate equal to */
                checkDate?: string[];
                /** @description Filter: checkDate not equal to */
                checkDate__n?: string[];
                /** @description Filter: checkDate lower than */
                checkDate__lt?: string;
                /** @description Filter: checkDate lower than or equal to */
                checkDate__lte?: string;
                /** @description Filter: checkDate greater than */
                checkDate__gt?: string;
                /** @description Filter: checkDate greater than or equal to */
                checkDate__gte?: string;
                /** @description Filter: checkDate is empty (null, or an empty string) for true, isn't for false */
                checkDate__empty?: boolean;
                /** @description Filter: exemptionExpirationDate equal to */
                exemptionExpirationDate?: string[];
                /** @description Filter: exemptionExpirationDate not equal to */
                exemptionExpirationDate__n?: string[];
                /** @description Filter: exemptionExpirationDate lower than */
                exemptionExpirationDate__lt?: string;
                /** @description Filter: exemptionExpirationDate lower than or equal to */
                exemptionExpirationDate__lte?: string;
                /** @description Filter: exemptionExpirationDate greater than */
                exemptionExpirationDate__gt?: string;
                /** @description Filter: exemptionExpirationDate greater than or equal to */
                exemptionExpirationDate__gte?: string;
                /** @description Filter: exemptionExpirationDate is empty (null, or an empty string) for true, isn't for false */
                exemptionExpirationDate__empty?: boolean;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Stats"];
                    "application/xml": components["schemas"]["Stats"];
                    "application/yaml": components["schemas"]["Stats"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
        };
    };
    listComplianceResults: {
        parameters: {
            query?: {
                /** @description Position to continue the list from: the cursor of the next link of the previous page (opaque); only the limit and the selection parameters can change from a page to the next one */
                cursor?: components["parameters"]["Cursor"];
                /** @description Number of items of the page (0: all the items); by default, the page size of the server (100 unless configured otherwise) */
                limit?: components["parameters"]["Limit"];
                /** @description Sort fields, comma-separated, - for a descending order */
                sort?: ("device" | "-device" | "deviceName" | "-deviceName" | "rule" | "-rule" | "ruleName" | "-ruleName" | "policy" | "-policy" | "policyName" | "-policyName" | "result" | "-result" | "checkDate" | "-checkDate" | "exemptionExpirationDate" | "-exemptionExpirationDate")[];
                /** @description Free text search; fields: deviceName, ruleName, policyName */
                q?: string;
                /** @description true to count the matching items (in count; not counted by default) */
                count?: components["parameters"]["Count"];
                /** @description View of the items: brief (the declared schema), or full (all the properties of the object) */
                view?: components["parameters"]["ListView"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["DeviceComplianceResultExpand"][];
                /** @description Filter: device equal to */
                device?: number[];
                /** @description Filter: device not equal to */
                device__n?: number[];
                /** @description Filter: device is empty (null, or an empty string) for true, isn't for false */
                device__empty?: boolean;
                /** @description Filter: deviceName equal to */
                deviceName?: string[];
                /** @description Filter: deviceName not equal to */
                deviceName__n?: string[];
                /** @description Filter: deviceName equal to, ignoring the case */
                deviceName__ie?: string[];
                /** @description Filter: deviceName not equal to, ignoring the case */
                deviceName__nie?: string[];
                /** @description Filter: deviceName contains, ignoring the case */
                deviceName__ic?: string[];
                /** @description Filter: deviceName doesn't contain, ignoring the case */
                deviceName__nic?: string[];
                /** @description Filter: deviceName starts with, ignoring the case */
                deviceName__isw?: string[];
                /** @description Filter: deviceName doesn't start with, ignoring the case */
                deviceName__nisw?: string[];
                /** @description Filter: deviceName ends with, ignoring the case */
                deviceName__iew?: string[];
                /** @description Filter: deviceName doesn't end with, ignoring the case */
                deviceName__niew?: string[];
                /** @description Filter: deviceName matches the (POSIX) regular expression */
                deviceName__regex?: string[];
                /** @description Filter: deviceName matches the (POSIX) regular expression, ignoring the case */
                deviceName__iregex?: string[];
                /** @description Filter: deviceName is empty (null, or an empty string) for true, isn't for false */
                deviceName__empty?: boolean;
                /** @description Filter: mgmtDomain equal to */
                mgmtDomain?: number[];
                /** @description Filter: mgmtDomain not equal to */
                mgmtDomain__n?: number[];
                /** @description Filter: mgmtDomain is empty (null, or an empty string) for true, isn't for false */
                mgmtDomain__empty?: boolean;
                /** @description Filter: group equal to */
                group?: number[];
                /** @description Filter: group not equal to */
                group__n?: number[];
                /** @description Filter: rule equal to */
                rule?: number[];
                /** @description Filter: rule not equal to */
                rule__n?: number[];
                /** @description Filter: rule is empty (null, or an empty string) for true, isn't for false */
                rule__empty?: boolean;
                /** @description Filter: ruleName equal to */
                ruleName?: string[];
                /** @description Filter: ruleName not equal to */
                ruleName__n?: string[];
                /** @description Filter: ruleName equal to, ignoring the case */
                ruleName__ie?: string[];
                /** @description Filter: ruleName not equal to, ignoring the case */
                ruleName__nie?: string[];
                /** @description Filter: ruleName contains, ignoring the case */
                ruleName__ic?: string[];
                /** @description Filter: ruleName doesn't contain, ignoring the case */
                ruleName__nic?: string[];
                /** @description Filter: ruleName starts with, ignoring the case */
                ruleName__isw?: string[];
                /** @description Filter: ruleName doesn't start with, ignoring the case */
                ruleName__nisw?: string[];
                /** @description Filter: ruleName ends with, ignoring the case */
                ruleName__iew?: string[];
                /** @description Filter: ruleName doesn't end with, ignoring the case */
                ruleName__niew?: string[];
                /** @description Filter: ruleName matches the (POSIX) regular expression */
                ruleName__regex?: string[];
                /** @description Filter: ruleName matches the (POSIX) regular expression, ignoring the case */
                ruleName__iregex?: string[];
                /** @description Filter: ruleName is empty (null, or an empty string) for true, isn't for false */
                ruleName__empty?: boolean;
                /** @description Filter: policy equal to */
                policy?: number[];
                /** @description Filter: policy not equal to */
                policy__n?: number[];
                /** @description Filter: policy is empty (null, or an empty string) for true, isn't for false */
                policy__empty?: boolean;
                /** @description Filter: policyName equal to */
                policyName?: string[];
                /** @description Filter: policyName not equal to */
                policyName__n?: string[];
                /** @description Filter: policyName equal to, ignoring the case */
                policyName__ie?: string[];
                /** @description Filter: policyName not equal to, ignoring the case */
                policyName__nie?: string[];
                /** @description Filter: policyName contains, ignoring the case */
                policyName__ic?: string[];
                /** @description Filter: policyName doesn't contain, ignoring the case */
                policyName__nic?: string[];
                /** @description Filter: policyName starts with, ignoring the case */
                policyName__isw?: string[];
                /** @description Filter: policyName doesn't start with, ignoring the case */
                policyName__nisw?: string[];
                /** @description Filter: policyName ends with, ignoring the case */
                policyName__iew?: string[];
                /** @description Filter: policyName doesn't end with, ignoring the case */
                policyName__niew?: string[];
                /** @description Filter: policyName matches the (POSIX) regular expression */
                policyName__regex?: string[];
                /** @description Filter: policyName matches the (POSIX) regular expression, ignoring the case */
                policyName__iregex?: string[];
                /** @description Filter: policyName is empty (null, or an empty string) for true, isn't for false */
                policyName__empty?: boolean;
                /** @description Filter: result equal to */
                result?: ("CONFORMING" | "EXEMPTED" | "INVALIDRULE" | "DISABLED" | "NONCONFORMING" | "NOTAPPLICABLE")[];
                /** @description Filter: result not equal to */
                result__n?: ("CONFORMING" | "EXEMPTED" | "INVALIDRULE" | "DISABLED" | "NONCONFORMING" | "NOTAPPLICABLE")[];
                /** @description Filter: result is empty (null, or an empty string) for true, isn't for false */
                result__empty?: boolean;
                /** @description Filter: checkDate equal to */
                checkDate?: string[];
                /** @description Filter: checkDate not equal to */
                checkDate__n?: string[];
                /** @description Filter: checkDate lower than */
                checkDate__lt?: string;
                /** @description Filter: checkDate lower than or equal to */
                checkDate__lte?: string;
                /** @description Filter: checkDate greater than */
                checkDate__gt?: string;
                /** @description Filter: checkDate greater than or equal to */
                checkDate__gte?: string;
                /** @description Filter: checkDate is empty (null, or an empty string) for true, isn't for false */
                checkDate__empty?: boolean;
                /** @description Filter: exemptionExpirationDate equal to */
                exemptionExpirationDate?: string[];
                /** @description Filter: exemptionExpirationDate not equal to */
                exemptionExpirationDate__n?: string[];
                /** @description Filter: exemptionExpirationDate lower than */
                exemptionExpirationDate__lt?: string;
                /** @description Filter: exemptionExpirationDate lower than or equal to */
                exemptionExpirationDate__lte?: string;
                /** @description Filter: exemptionExpirationDate greater than */
                exemptionExpirationDate__gt?: string;
                /** @description Filter: exemptionExpirationDate greater than or equal to */
                exemptionExpirationDate__gte?: string;
                /** @description Filter: exemptionExpirationDate is empty (null, or an empty string) for true, isn't for false */
                exemptionExpirationDate__empty?: boolean;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    Link: components["headers"]["Link"];
                    "X-Total-Count": components["headers"]["X-Total-Count"];
                    "Content-Disposition": components["headers"]["Content-Disposition"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ListResponseDeviceComplianceResult"];
                    "application/xml": components["schemas"]["ListResponseDeviceComplianceResult"];
                    "application/yaml": components["schemas"]["ListResponseDeviceComplianceResult"];
                    "text/csv": string;
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": string;
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
        };
    };
    listDeviceComplianceResults: {
        parameters: {
            query?: {
                /** @description Position to continue the list from: the cursor of the next link of the previous page (opaque); only the limit and the selection parameters can change from a page to the next one */
                cursor?: components["parameters"]["Cursor"];
                /** @description Number of items of the page (0: all the items); by default, the page size of the server (100 unless configured otherwise) */
                limit?: components["parameters"]["Limit"];
                /** @description Sort fields, comma-separated, - for a descending order */
                sort?: ("ruleName" | "-ruleName" | "policy" | "-policy" | "policyName" | "-policyName" | "result" | "-result" | "checkDate" | "-checkDate" | "exemptionExpirationDate" | "-exemptionExpirationDate")[];
                /** @description Free text search; fields: ruleName, policyName */
                q?: string;
                /** @description true to count the matching items (in count; not counted by default) */
                count?: components["parameters"]["Count"];
                /** @description View of the items: brief (the declared schema), or full (all the properties of the object) */
                view?: components["parameters"]["ListView"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["DeviceComplianceResultExpand"][];
                /** @description Filter: rule equal to */
                rule?: number[];
                /** @description Filter: rule not equal to */
                rule__n?: number[];
                /** @description Filter: rule is empty (null, or an empty string) for true, isn't for false */
                rule__empty?: boolean;
                /** @description Filter: ruleName equal to */
                ruleName?: string[];
                /** @description Filter: ruleName not equal to */
                ruleName__n?: string[];
                /** @description Filter: ruleName equal to, ignoring the case */
                ruleName__ie?: string[];
                /** @description Filter: ruleName not equal to, ignoring the case */
                ruleName__nie?: string[];
                /** @description Filter: ruleName contains, ignoring the case */
                ruleName__ic?: string[];
                /** @description Filter: ruleName doesn't contain, ignoring the case */
                ruleName__nic?: string[];
                /** @description Filter: ruleName starts with, ignoring the case */
                ruleName__isw?: string[];
                /** @description Filter: ruleName doesn't start with, ignoring the case */
                ruleName__nisw?: string[];
                /** @description Filter: ruleName ends with, ignoring the case */
                ruleName__iew?: string[];
                /** @description Filter: ruleName doesn't end with, ignoring the case */
                ruleName__niew?: string[];
                /** @description Filter: ruleName matches the (POSIX) regular expression */
                ruleName__regex?: string[];
                /** @description Filter: ruleName matches the (POSIX) regular expression, ignoring the case */
                ruleName__iregex?: string[];
                /** @description Filter: ruleName is empty (null, or an empty string) for true, isn't for false */
                ruleName__empty?: boolean;
                /** @description Filter: policy equal to */
                policy?: number[];
                /** @description Filter: policy not equal to */
                policy__n?: number[];
                /** @description Filter: policy is empty (null, or an empty string) for true, isn't for false */
                policy__empty?: boolean;
                /** @description Filter: policyName equal to */
                policyName?: string[];
                /** @description Filter: policyName not equal to */
                policyName__n?: string[];
                /** @description Filter: policyName equal to, ignoring the case */
                policyName__ie?: string[];
                /** @description Filter: policyName not equal to, ignoring the case */
                policyName__nie?: string[];
                /** @description Filter: policyName contains, ignoring the case */
                policyName__ic?: string[];
                /** @description Filter: policyName doesn't contain, ignoring the case */
                policyName__nic?: string[];
                /** @description Filter: policyName starts with, ignoring the case */
                policyName__isw?: string[];
                /** @description Filter: policyName doesn't start with, ignoring the case */
                policyName__nisw?: string[];
                /** @description Filter: policyName ends with, ignoring the case */
                policyName__iew?: string[];
                /** @description Filter: policyName doesn't end with, ignoring the case */
                policyName__niew?: string[];
                /** @description Filter: policyName matches the (POSIX) regular expression */
                policyName__regex?: string[];
                /** @description Filter: policyName matches the (POSIX) regular expression, ignoring the case */
                policyName__iregex?: string[];
                /** @description Filter: policyName is empty (null, or an empty string) for true, isn't for false */
                policyName__empty?: boolean;
                /** @description Filter: result equal to */
                result?: ("CONFORMING" | "EXEMPTED" | "INVALIDRULE" | "DISABLED" | "NONCONFORMING" | "NOTAPPLICABLE")[];
                /** @description Filter: result not equal to */
                result__n?: ("CONFORMING" | "EXEMPTED" | "INVALIDRULE" | "DISABLED" | "NONCONFORMING" | "NOTAPPLICABLE")[];
                /** @description Filter: result is empty (null, or an empty string) for true, isn't for false */
                result__empty?: boolean;
                /** @description Filter: checkDate equal to */
                checkDate?: string[];
                /** @description Filter: checkDate not equal to */
                checkDate__n?: string[];
                /** @description Filter: checkDate lower than */
                checkDate__lt?: string;
                /** @description Filter: checkDate lower than or equal to */
                checkDate__lte?: string;
                /** @description Filter: checkDate greater than */
                checkDate__gt?: string;
                /** @description Filter: checkDate greater than or equal to */
                checkDate__gte?: string;
                /** @description Filter: checkDate is empty (null, or an empty string) for true, isn't for false */
                checkDate__empty?: boolean;
                /** @description Filter: exemptionExpirationDate equal to */
                exemptionExpirationDate?: string[];
                /** @description Filter: exemptionExpirationDate not equal to */
                exemptionExpirationDate__n?: string[];
                /** @description Filter: exemptionExpirationDate lower than */
                exemptionExpirationDate__lt?: string;
                /** @description Filter: exemptionExpirationDate lower than or equal to */
                exemptionExpirationDate__lte?: string;
                /** @description Filter: exemptionExpirationDate greater than */
                exemptionExpirationDate__gt?: string;
                /** @description Filter: exemptionExpirationDate greater than or equal to */
                exemptionExpirationDate__gte?: string;
                /** @description Filter: exemptionExpirationDate is empty (null, or an empty string) for true, isn't for false */
                exemptionExpirationDate__empty?: boolean;
            };
            header?: never;
            path: {
                /** @description Device ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    Link: components["headers"]["Link"];
                    "X-Total-Count": components["headers"]["X-Total-Count"];
                    "Content-Disposition": components["headers"]["Content-Disposition"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ListResponseDeviceComplianceResult"];
                    "application/xml": components["schemas"]["ListResponseDeviceComplianceResult"];
                    "application/yaml": components["schemas"]["ListResponseDeviceComplianceResult"];
                    "text/csv": string;
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": string;
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            404: components["responses"]["NotFound"];
        };
    };
    listHardwareRules: {
        parameters: {
            query?: {
                /** @description Position to continue the list from: the cursor of the next link of the previous page (opaque); only the limit and the selection parameters can change from a page to the next one */
                cursor?: components["parameters"]["Cursor"];
                /** @description Number of items of the page (0: all the items); by default, the page size of the server (100 unless configured otherwise) */
                limit?: components["parameters"]["Limit"];
                /** @description Sort fields, comma-separated, - for a descending order */
                sort?: ("id" | "-id" | "driver" | "-driver" | "family" | "-family" | "partNumber" | "-partNumber" | "eosDate" | "-eosDate" | "eolDate" | "-eolDate")[];
                /** @description Free text search; fields: family, partNumber */
                q?: string;
                /** @description true to count the matching items (in count; not counted by default) */
                count?: components["parameters"]["Count"];
                /** @description View of the items: brief (the declared schema), or full (all the properties of the object) */
                view?: components["parameters"]["ListView"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["HardwareRuleExpand"][];
                /** @description Filter: id equal to */
                id?: number[];
                /** @description Filter: id not equal to */
                id__n?: number[];
                /** @description Filter: id lower than */
                id__lt?: number;
                /** @description Filter: id lower than or equal to */
                id__lte?: number;
                /** @description Filter: id greater than */
                id__gt?: number;
                /** @description Filter: id greater than or equal to */
                id__gte?: number;
                /** @description Filter: targetGroup equal to */
                targetGroup?: number[];
                /** @description Filter: targetGroup not equal to */
                targetGroup__n?: number[];
                /** @description Filter: targetGroup is empty (null, or an empty string) for true, isn't for false */
                targetGroup__empty?: boolean;
                /** @description Filter: driver equal to */
                driver?: string[];
                /** @description Filter: driver not equal to */
                driver__n?: string[];
                /** @description Filter: driver equal to, ignoring the case */
                driver__ie?: string[];
                /** @description Filter: driver not equal to, ignoring the case */
                driver__nie?: string[];
                /** @description Filter: driver contains, ignoring the case */
                driver__ic?: string[];
                /** @description Filter: driver doesn't contain, ignoring the case */
                driver__nic?: string[];
                /** @description Filter: driver starts with, ignoring the case */
                driver__isw?: string[];
                /** @description Filter: driver doesn't start with, ignoring the case */
                driver__nisw?: string[];
                /** @description Filter: driver ends with, ignoring the case */
                driver__iew?: string[];
                /** @description Filter: driver doesn't end with, ignoring the case */
                driver__niew?: string[];
                /** @description Filter: driver matches the (POSIX) regular expression */
                driver__regex?: string[];
                /** @description Filter: driver matches the (POSIX) regular expression, ignoring the case */
                driver__iregex?: string[];
                /** @description Filter: driver is empty (null, or an empty string) for true, isn't for false */
                driver__empty?: boolean;
                /** @description Filter: family equal to */
                family?: string[];
                /** @description Filter: family not equal to */
                family__n?: string[];
                /** @description Filter: family equal to, ignoring the case */
                family__ie?: string[];
                /** @description Filter: family not equal to, ignoring the case */
                family__nie?: string[];
                /** @description Filter: family contains, ignoring the case */
                family__ic?: string[];
                /** @description Filter: family doesn't contain, ignoring the case */
                family__nic?: string[];
                /** @description Filter: family starts with, ignoring the case */
                family__isw?: string[];
                /** @description Filter: family doesn't start with, ignoring the case */
                family__nisw?: string[];
                /** @description Filter: family ends with, ignoring the case */
                family__iew?: string[];
                /** @description Filter: family doesn't end with, ignoring the case */
                family__niew?: string[];
                /** @description Filter: family matches the (POSIX) regular expression */
                family__regex?: string[];
                /** @description Filter: family matches the (POSIX) regular expression, ignoring the case */
                family__iregex?: string[];
                /** @description Filter: family is empty (null, or an empty string) for true, isn't for false */
                family__empty?: boolean;
                /** @description Filter: familyRegExp equal to */
                familyRegExp?: boolean[];
                /** @description Filter: partNumber equal to */
                partNumber?: string[];
                /** @description Filter: partNumber not equal to */
                partNumber__n?: string[];
                /** @description Filter: partNumber equal to, ignoring the case */
                partNumber__ie?: string[];
                /** @description Filter: partNumber not equal to, ignoring the case */
                partNumber__nie?: string[];
                /** @description Filter: partNumber contains, ignoring the case */
                partNumber__ic?: string[];
                /** @description Filter: partNumber doesn't contain, ignoring the case */
                partNumber__nic?: string[];
                /** @description Filter: partNumber starts with, ignoring the case */
                partNumber__isw?: string[];
                /** @description Filter: partNumber doesn't start with, ignoring the case */
                partNumber__nisw?: string[];
                /** @description Filter: partNumber ends with, ignoring the case */
                partNumber__iew?: string[];
                /** @description Filter: partNumber doesn't end with, ignoring the case */
                partNumber__niew?: string[];
                /** @description Filter: partNumber matches the (POSIX) regular expression */
                partNumber__regex?: string[];
                /** @description Filter: partNumber matches the (POSIX) regular expression, ignoring the case */
                partNumber__iregex?: string[];
                /** @description Filter: partNumber is empty (null, or an empty string) for true, isn't for false */
                partNumber__empty?: boolean;
                /** @description Filter: partNumberRegExp equal to */
                partNumberRegExp?: boolean[];
                /** @description Filter: eosDate equal to */
                eosDate?: string[];
                /** @description Filter: eosDate not equal to */
                eosDate__n?: string[];
                /** @description Filter: eosDate lower than */
                eosDate__lt?: string;
                /** @description Filter: eosDate lower than or equal to */
                eosDate__lte?: string;
                /** @description Filter: eosDate greater than */
                eosDate__gt?: string;
                /** @description Filter: eosDate greater than or equal to */
                eosDate__gte?: string;
                /** @description Filter: eosDate is empty (null, or an empty string) for true, isn't for false */
                eosDate__empty?: boolean;
                /** @description Filter: eolDate equal to */
                eolDate?: string[];
                /** @description Filter: eolDate not equal to */
                eolDate__n?: string[];
                /** @description Filter: eolDate lower than */
                eolDate__lt?: string;
                /** @description Filter: eolDate lower than or equal to */
                eolDate__lte?: string;
                /** @description Filter: eolDate greater than */
                eolDate__gt?: string;
                /** @description Filter: eolDate greater than or equal to */
                eolDate__gte?: string;
                /** @description Filter: eolDate is empty (null, or an empty string) for true, isn't for false */
                eolDate__empty?: boolean;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    Link: components["headers"]["Link"];
                    "X-Total-Count": components["headers"]["X-Total-Count"];
                    "Content-Disposition": components["headers"]["Content-Disposition"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ListResponseHardwareRule"];
                    "application/xml": components["schemas"]["ListResponseHardwareRule"];
                    "application/yaml": components["schemas"]["ListResponseHardwareRule"];
                    "text/csv": string;
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": string;
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
        };
    };
    createHardwareRule: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["HardwareRuleExpand"][];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["HardwareRuleRequest"];
                "application/xml": components["schemas"]["HardwareRuleRequest"];
                "application/yaml": components["schemas"]["HardwareRuleRequest"];
            };
        };
        responses: {
            /** @description Created (Location: the new object) */
            201: {
                headers: {
                    Location: components["headers"]["Location"];
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["HardwareRule"];
                    "application/xml": components["schemas"]["HardwareRule"];
                    "application/yaml": components["schemas"]["HardwareRule"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            409: components["responses"]["Conflict"];
        };
    };
    getHardwareRule: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["HardwareRuleExpand"][];
            };
            header?: never;
            path: {
                /** @description Hardware rule ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["HardwareRule"];
                    "application/xml": components["schemas"]["HardwareRule"];
                    "application/yaml": components["schemas"]["HardwareRule"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            404: components["responses"]["NotFound"];
        };
    };
    replaceHardwareRule: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["HardwareRuleExpand"][];
            };
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description Hardware rule ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["HardwareRuleRequest"];
                "application/xml": components["schemas"]["HardwareRuleRequest"];
                "application/yaml": components["schemas"]["HardwareRuleRequest"];
            };
        };
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["HardwareRule"];
                    "application/xml": components["schemas"]["HardwareRule"];
                    "application/yaml": components["schemas"]["HardwareRule"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    deleteHardwareRule: {
        parameters: {
            query?: never;
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description Hardware rule ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description No content */
            204: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    updateHardwareRule: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["HardwareRuleExpand"][];
            };
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description Hardware rule ID */
                id: number;
            };
            cookie?: never;
        };
        /** @description The properties to change */
        requestBody: {
            content: {
                "application/merge-patch+json": components["schemas"]["HardwareRulePatch"];
                "application/json": components["schemas"]["HardwareRulePatch"];
                "application/xml": components["schemas"]["HardwareRulePatch"];
                "application/yaml": components["schemas"]["HardwareRulePatch"];
            };
        };
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["HardwareRule"];
                    "application/xml": components["schemas"]["HardwareRule"];
                    "application/yaml": components["schemas"]["HardwareRule"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    listPolicies: {
        parameters: {
            query?: {
                /** @description Position to continue the list from: the cursor of the next link of the previous page (opaque); only the limit and the selection parameters can change from a page to the next one */
                cursor?: components["parameters"]["Cursor"];
                /** @description Number of items of the page (0: all the items); by default, the page size of the server (100 unless configured otherwise) */
                limit?: components["parameters"]["Limit"];
                /** @description Sort fields, comma-separated, - for a descending order */
                sort?: ("id" | "-id" | "name" | "-name")[];
                /** @description Free text search; fields: name */
                q?: string;
                /** @description true to count the matching items (in count; not counted by default) */
                count?: components["parameters"]["Count"];
                /** @description View of the items: brief (the declared schema), or full (all the properties of the object) */
                view?: components["parameters"]["ListView"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["PolicyExpand"][];
                /** @description Filter: id equal to */
                id?: number[];
                /** @description Filter: id not equal to */
                id__n?: number[];
                /** @description Filter: id lower than */
                id__lt?: number;
                /** @description Filter: id lower than or equal to */
                id__lte?: number;
                /** @description Filter: id greater than */
                id__gt?: number;
                /** @description Filter: id greater than or equal to */
                id__gte?: number;
                /** @description Filter: name equal to */
                name?: string[];
                /** @description Filter: name not equal to */
                name__n?: string[];
                /** @description Filter: name equal to, ignoring the case */
                name__ie?: string[];
                /** @description Filter: name not equal to, ignoring the case */
                name__nie?: string[];
                /** @description Filter: name contains, ignoring the case */
                name__ic?: string[];
                /** @description Filter: name doesn't contain, ignoring the case */
                name__nic?: string[];
                /** @description Filter: name starts with, ignoring the case */
                name__isw?: string[];
                /** @description Filter: name doesn't start with, ignoring the case */
                name__nisw?: string[];
                /** @description Filter: name ends with, ignoring the case */
                name__iew?: string[];
                /** @description Filter: name doesn't end with, ignoring the case */
                name__niew?: string[];
                /** @description Filter: name matches the (POSIX) regular expression */
                name__regex?: string[];
                /** @description Filter: name matches the (POSIX) regular expression, ignoring the case */
                name__iregex?: string[];
                /** @description Filter: name is empty (null, or an empty string) for true, isn't for false */
                name__empty?: boolean;
                /** @description Filter: targetGroup equal to */
                targetGroup?: number[];
                /** @description Filter: targetGroup not equal to */
                targetGroup__n?: number[];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    Link: components["headers"]["Link"];
                    "X-Total-Count": components["headers"]["X-Total-Count"];
                    "Content-Disposition": components["headers"]["Content-Disposition"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ListResponsePolicy"];
                    "application/xml": components["schemas"]["ListResponsePolicy"];
                    "application/yaml": components["schemas"]["ListResponsePolicy"];
                    "text/csv": string;
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": string;
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
        };
    };
    createPolicy: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["PolicyExpand"][];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["PolicyRequest"];
                "application/xml": components["schemas"]["PolicyRequest"];
                "application/yaml": components["schemas"]["PolicyRequest"];
            };
        };
        responses: {
            /** @description Created (Location: the new object) */
            201: {
                headers: {
                    Location: components["headers"]["Location"];
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Policy"];
                    "application/xml": components["schemas"]["Policy"];
                    "application/yaml": components["schemas"]["Policy"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            409: components["responses"]["Conflict"];
        };
    };
    getPolicy: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["PolicyExpand"][];
            };
            header?: never;
            path: {
                /** @description Policy ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Policy"];
                    "application/xml": components["schemas"]["Policy"];
                    "application/yaml": components["schemas"]["Policy"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            404: components["responses"]["NotFound"];
        };
    };
    replacePolicy: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["PolicyExpand"][];
            };
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description Policy ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["PolicyRequest"];
                "application/xml": components["schemas"]["PolicyRequest"];
                "application/yaml": components["schemas"]["PolicyRequest"];
            };
        };
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Policy"];
                    "application/xml": components["schemas"]["Policy"];
                    "application/yaml": components["schemas"]["Policy"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    deletePolicy: {
        parameters: {
            query?: never;
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description Policy ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description No content */
            204: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    updatePolicy: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["PolicyExpand"][];
            };
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description Policy ID */
                id: number;
            };
            cookie?: never;
        };
        /** @description The properties to change */
        requestBody: {
            content: {
                "application/merge-patch+json": components["schemas"]["PolicyPatch"];
                "application/json": components["schemas"]["PolicyPatch"];
                "application/xml": components["schemas"]["PolicyPatch"];
                "application/yaml": components["schemas"]["PolicyPatch"];
            };
        };
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Policy"];
                    "application/xml": components["schemas"]["Policy"];
                    "application/yaml": components["schemas"]["Policy"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    listPolicyRules: {
        parameters: {
            query?: {
                /** @description Position to continue the list from: the cursor of the next link of the previous page (opaque); only the limit and the selection parameters can change from a page to the next one */
                cursor?: components["parameters"]["Cursor"];
                /** @description Number of items of the page (0: all the items); by default, the page size of the server (100 unless configured otherwise) */
                limit?: components["parameters"]["Limit"];
                /** @description Sort fields, comma-separated, - for a descending order */
                sort?: ("id" | "-id" | "name" | "-name" | "type" | "-type" | "enabled" | "-enabled" | "field" | "-field" | "driver" | "-driver")[];
                /** @description Free text search; fields: name, text */
                q?: string;
                /** @description true to count the matching items (in count; not counted by default) */
                count?: components["parameters"]["Count"];
                /** @description View of the items: brief (the declared schema), or full (all the properties of the object) */
                view?: components["parameters"]["ListView"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["RuleExpand"][];
                /** @description Filter: id equal to */
                id?: number[];
                /** @description Filter: id not equal to */
                id__n?: number[];
                /** @description Filter: id lower than */
                id__lt?: number;
                /** @description Filter: id lower than or equal to */
                id__lte?: number;
                /** @description Filter: id greater than */
                id__gt?: number;
                /** @description Filter: id greater than or equal to */
                id__gte?: number;
                /** @description Filter: name equal to */
                name?: string[];
                /** @description Filter: name not equal to */
                name__n?: string[];
                /** @description Filter: name equal to, ignoring the case */
                name__ie?: string[];
                /** @description Filter: name not equal to, ignoring the case */
                name__nie?: string[];
                /** @description Filter: name contains, ignoring the case */
                name__ic?: string[];
                /** @description Filter: name doesn't contain, ignoring the case */
                name__nic?: string[];
                /** @description Filter: name starts with, ignoring the case */
                name__isw?: string[];
                /** @description Filter: name doesn't start with, ignoring the case */
                name__nisw?: string[];
                /** @description Filter: name ends with, ignoring the case */
                name__iew?: string[];
                /** @description Filter: name doesn't end with, ignoring the case */
                name__niew?: string[];
                /** @description Filter: name matches the (POSIX) regular expression */
                name__regex?: string[];
                /** @description Filter: name matches the (POSIX) regular expression, ignoring the case */
                name__iregex?: string[];
                /** @description Filter: name is empty (null, or an empty string) for true, isn't for false */
                name__empty?: boolean;
                /** @description Filter: type equal to */
                type?: ("JAVASCRIPT" | "PYTHON" | "TEXT")[];
                /** @description Filter: type not equal to */
                type__n?: ("JAVASCRIPT" | "PYTHON" | "TEXT")[];
                /** @description Filter: type is empty (null, or an empty string) for true, isn't for false */
                type__empty?: boolean;
                /** @description Filter: enabled equal to */
                enabled?: boolean[];
                /** @description Filter: field equal to */
                field?: string[];
                /** @description Filter: field not equal to */
                field__n?: string[];
                /** @description Filter: field equal to, ignoring the case */
                field__ie?: string[];
                /** @description Filter: field not equal to, ignoring the case */
                field__nie?: string[];
                /** @description Filter: field contains, ignoring the case */
                field__ic?: string[];
                /** @description Filter: field doesn't contain, ignoring the case */
                field__nic?: string[];
                /** @description Filter: field starts with, ignoring the case */
                field__isw?: string[];
                /** @description Filter: field doesn't start with, ignoring the case */
                field__nisw?: string[];
                /** @description Filter: field ends with, ignoring the case */
                field__iew?: string[];
                /** @description Filter: field doesn't end with, ignoring the case */
                field__niew?: string[];
                /** @description Filter: field matches the (POSIX) regular expression */
                field__regex?: string[];
                /** @description Filter: field matches the (POSIX) regular expression, ignoring the case */
                field__iregex?: string[];
                /** @description Filter: field is empty (null, or an empty string) for true, isn't for false */
                field__empty?: boolean;
                /** @description Filter: driver equal to */
                driver?: string[];
                /** @description Filter: driver not equal to */
                driver__n?: string[];
                /** @description Filter: driver equal to, ignoring the case */
                driver__ie?: string[];
                /** @description Filter: driver not equal to, ignoring the case */
                driver__nie?: string[];
                /** @description Filter: driver contains, ignoring the case */
                driver__ic?: string[];
                /** @description Filter: driver doesn't contain, ignoring the case */
                driver__nic?: string[];
                /** @description Filter: driver starts with, ignoring the case */
                driver__isw?: string[];
                /** @description Filter: driver doesn't start with, ignoring the case */
                driver__nisw?: string[];
                /** @description Filter: driver ends with, ignoring the case */
                driver__iew?: string[];
                /** @description Filter: driver doesn't end with, ignoring the case */
                driver__niew?: string[];
                /** @description Filter: driver matches the (POSIX) regular expression */
                driver__regex?: string[];
                /** @description Filter: driver matches the (POSIX) regular expression, ignoring the case */
                driver__iregex?: string[];
                /** @description Filter: driver is empty (null, or an empty string) for true, isn't for false */
                driver__empty?: boolean;
                /** @description Filter: text equal to */
                text?: string[];
                /** @description Filter: text not equal to */
                text__n?: string[];
                /** @description Filter: text equal to, ignoring the case */
                text__ie?: string[];
                /** @description Filter: text not equal to, ignoring the case */
                text__nie?: string[];
                /** @description Filter: text contains, ignoring the case */
                text__ic?: string[];
                /** @description Filter: text doesn't contain, ignoring the case */
                text__nic?: string[];
                /** @description Filter: text starts with, ignoring the case */
                text__isw?: string[];
                /** @description Filter: text doesn't start with, ignoring the case */
                text__nisw?: string[];
                /** @description Filter: text ends with, ignoring the case */
                text__iew?: string[];
                /** @description Filter: text doesn't end with, ignoring the case */
                text__niew?: string[];
                /** @description Filter: text matches the (POSIX) regular expression */
                text__regex?: string[];
                /** @description Filter: text matches the (POSIX) regular expression, ignoring the case */
                text__iregex?: string[];
                /** @description Filter: text is empty (null, or an empty string) for true, isn't for false */
                text__empty?: boolean;
            };
            header?: never;
            path: {
                /** @description Policy ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    Link: components["headers"]["Link"];
                    "X-Total-Count": components["headers"]["X-Total-Count"];
                    "Content-Disposition": components["headers"]["Content-Disposition"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ListResponseRule"];
                    "application/xml": components["schemas"]["ListResponseRule"];
                    "application/yaml": components["schemas"]["ListResponseRule"];
                    "text/csv": string;
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": string;
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            404: components["responses"]["NotFound"];
        };
    };
    listRules: {
        parameters: {
            query?: {
                /** @description Position to continue the list from: the cursor of the next link of the previous page (opaque); only the limit and the selection parameters can change from a page to the next one */
                cursor?: components["parameters"]["Cursor"];
                /** @description Number of items of the page (0: all the items); by default, the page size of the server (100 unless configured otherwise) */
                limit?: components["parameters"]["Limit"];
                /** @description Sort fields, comma-separated, - for a descending order */
                sort?: ("id" | "-id" | "name" | "-name" | "type" | "-type" | "enabled" | "-enabled" | "field" | "-field" | "driver" | "-driver")[];
                /** @description Free text search; fields: name, text */
                q?: string;
                /** @description true to count the matching items (in count; not counted by default) */
                count?: components["parameters"]["Count"];
                /** @description View of the items: brief (the declared schema), or full (all the properties of the object) */
                view?: components["parameters"]["ListView"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["RuleExpand"][];
                /** @description Filter: id equal to */
                id?: number[];
                /** @description Filter: id not equal to */
                id__n?: number[];
                /** @description Filter: id lower than */
                id__lt?: number;
                /** @description Filter: id lower than or equal to */
                id__lte?: number;
                /** @description Filter: id greater than */
                id__gt?: number;
                /** @description Filter: id greater than or equal to */
                id__gte?: number;
                /** @description Filter: name equal to */
                name?: string[];
                /** @description Filter: name not equal to */
                name__n?: string[];
                /** @description Filter: name equal to, ignoring the case */
                name__ie?: string[];
                /** @description Filter: name not equal to, ignoring the case */
                name__nie?: string[];
                /** @description Filter: name contains, ignoring the case */
                name__ic?: string[];
                /** @description Filter: name doesn't contain, ignoring the case */
                name__nic?: string[];
                /** @description Filter: name starts with, ignoring the case */
                name__isw?: string[];
                /** @description Filter: name doesn't start with, ignoring the case */
                name__nisw?: string[];
                /** @description Filter: name ends with, ignoring the case */
                name__iew?: string[];
                /** @description Filter: name doesn't end with, ignoring the case */
                name__niew?: string[];
                /** @description Filter: name matches the (POSIX) regular expression */
                name__regex?: string[];
                /** @description Filter: name matches the (POSIX) regular expression, ignoring the case */
                name__iregex?: string[];
                /** @description Filter: name is empty (null, or an empty string) for true, isn't for false */
                name__empty?: boolean;
                /** @description Filter: type equal to */
                type?: ("JAVASCRIPT" | "PYTHON" | "TEXT")[];
                /** @description Filter: type not equal to */
                type__n?: ("JAVASCRIPT" | "PYTHON" | "TEXT")[];
                /** @description Filter: type is empty (null, or an empty string) for true, isn't for false */
                type__empty?: boolean;
                /** @description Filter: enabled equal to */
                enabled?: boolean[];
                /** @description Filter: policy equal to */
                policy?: number[];
                /** @description Filter: policy not equal to */
                policy__n?: number[];
                /** @description Filter: policy is empty (null, or an empty string) for true, isn't for false */
                policy__empty?: boolean;
                /** @description Filter: field equal to */
                field?: string[];
                /** @description Filter: field not equal to */
                field__n?: string[];
                /** @description Filter: field equal to, ignoring the case */
                field__ie?: string[];
                /** @description Filter: field not equal to, ignoring the case */
                field__nie?: string[];
                /** @description Filter: field contains, ignoring the case */
                field__ic?: string[];
                /** @description Filter: field doesn't contain, ignoring the case */
                field__nic?: string[];
                /** @description Filter: field starts with, ignoring the case */
                field__isw?: string[];
                /** @description Filter: field doesn't start with, ignoring the case */
                field__nisw?: string[];
                /** @description Filter: field ends with, ignoring the case */
                field__iew?: string[];
                /** @description Filter: field doesn't end with, ignoring the case */
                field__niew?: string[];
                /** @description Filter: field matches the (POSIX) regular expression */
                field__regex?: string[];
                /** @description Filter: field matches the (POSIX) regular expression, ignoring the case */
                field__iregex?: string[];
                /** @description Filter: field is empty (null, or an empty string) for true, isn't for false */
                field__empty?: boolean;
                /** @description Filter: driver equal to */
                driver?: string[];
                /** @description Filter: driver not equal to */
                driver__n?: string[];
                /** @description Filter: driver equal to, ignoring the case */
                driver__ie?: string[];
                /** @description Filter: driver not equal to, ignoring the case */
                driver__nie?: string[];
                /** @description Filter: driver contains, ignoring the case */
                driver__ic?: string[];
                /** @description Filter: driver doesn't contain, ignoring the case */
                driver__nic?: string[];
                /** @description Filter: driver starts with, ignoring the case */
                driver__isw?: string[];
                /** @description Filter: driver doesn't start with, ignoring the case */
                driver__nisw?: string[];
                /** @description Filter: driver ends with, ignoring the case */
                driver__iew?: string[];
                /** @description Filter: driver doesn't end with, ignoring the case */
                driver__niew?: string[];
                /** @description Filter: driver matches the (POSIX) regular expression */
                driver__regex?: string[];
                /** @description Filter: driver matches the (POSIX) regular expression, ignoring the case */
                driver__iregex?: string[];
                /** @description Filter: driver is empty (null, or an empty string) for true, isn't for false */
                driver__empty?: boolean;
                /** @description Filter: text equal to */
                text?: string[];
                /** @description Filter: text not equal to */
                text__n?: string[];
                /** @description Filter: text equal to, ignoring the case */
                text__ie?: string[];
                /** @description Filter: text not equal to, ignoring the case */
                text__nie?: string[];
                /** @description Filter: text contains, ignoring the case */
                text__ic?: string[];
                /** @description Filter: text doesn't contain, ignoring the case */
                text__nic?: string[];
                /** @description Filter: text starts with, ignoring the case */
                text__isw?: string[];
                /** @description Filter: text doesn't start with, ignoring the case */
                text__nisw?: string[];
                /** @description Filter: text ends with, ignoring the case */
                text__iew?: string[];
                /** @description Filter: text doesn't end with, ignoring the case */
                text__niew?: string[];
                /** @description Filter: text matches the (POSIX) regular expression */
                text__regex?: string[];
                /** @description Filter: text matches the (POSIX) regular expression, ignoring the case */
                text__iregex?: string[];
                /** @description Filter: text is empty (null, or an empty string) for true, isn't for false */
                text__empty?: boolean;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    Link: components["headers"]["Link"];
                    "X-Total-Count": components["headers"]["X-Total-Count"];
                    "Content-Disposition": components["headers"]["Content-Disposition"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ListResponseRule"];
                    "application/xml": components["schemas"]["ListResponseRule"];
                    "application/yaml": components["schemas"]["ListResponseRule"];
                    "text/csv": string;
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": string;
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
        };
    };
    createRule: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["RuleExpand"][];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["RuleRequest"];
                "application/xml": components["schemas"]["RuleRequest"];
                "application/yaml": components["schemas"]["RuleRequest"];
            };
        };
        responses: {
            /** @description Created (Location: the new object) */
            201: {
                headers: {
                    Location: components["headers"]["Location"];
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Rule"];
                    "application/xml": components["schemas"]["Rule"];
                    "application/yaml": components["schemas"]["Rule"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            409: components["responses"]["Conflict"];
        };
    };
    getRule: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["RuleExpand"][];
            };
            header?: never;
            path: {
                /** @description Rule ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Rule"];
                    "application/xml": components["schemas"]["Rule"];
                    "application/yaml": components["schemas"]["Rule"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            404: components["responses"]["NotFound"];
        };
    };
    replaceRule: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["RuleExpand"][];
            };
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description Rule ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["RuleRequest"];
                "application/xml": components["schemas"]["RuleRequest"];
                "application/yaml": components["schemas"]["RuleRequest"];
            };
        };
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Rule"];
                    "application/xml": components["schemas"]["Rule"];
                    "application/yaml": components["schemas"]["Rule"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    deleteRule: {
        parameters: {
            query?: never;
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description Rule ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description No content */
            204: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    updateRule: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["RuleExpand"][];
            };
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description Rule ID */
                id: number;
            };
            cookie?: never;
        };
        /** @description The properties to change */
        requestBody: {
            content: {
                "application/merge-patch+json": components["schemas"]["RulePatch"];
                "application/json": components["schemas"]["RulePatch"];
                "application/xml": components["schemas"]["RulePatch"];
                "application/yaml": components["schemas"]["RulePatch"];
            };
        };
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Rule"];
                    "application/xml": components["schemas"]["Rule"];
                    "application/yaml": components["schemas"]["Rule"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    listExemptions: {
        parameters: {
            query?: {
                /** @description Position to continue the list from: the cursor of the next link of the previous page (opaque); only the limit and the selection parameters can change from a page to the next one */
                cursor?: components["parameters"]["Cursor"];
                /** @description Number of items of the page (0: all the items); by default, the page size of the server (100 unless configured otherwise) */
                limit?: components["parameters"]["Limit"];
                /** @description Sort fields, comma-separated, - for a descending order */
                sort?: ("expirationDate" | "-expirationDate")[];
                /** @description Free text search */
                q?: string;
                /** @description true to count the matching items (in count; not counted by default) */
                count?: components["parameters"]["Count"];
                /** @description View of the items: brief (the declared schema), or full (all the properties of the object) */
                view?: components["parameters"]["ListView"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["ExemptionExpand"][];
                /** @description Filter: device equal to */
                device?: number[];
                /** @description Filter: device not equal to */
                device__n?: number[];
                /** @description Filter: device is empty (null, or an empty string) for true, isn't for false */
                device__empty?: boolean;
                /** @description Filter: expirationDate equal to */
                expirationDate?: string[];
                /** @description Filter: expirationDate not equal to */
                expirationDate__n?: string[];
                /** @description Filter: expirationDate lower than */
                expirationDate__lt?: string;
                /** @description Filter: expirationDate lower than or equal to */
                expirationDate__lte?: string;
                /** @description Filter: expirationDate greater than */
                expirationDate__gt?: string;
                /** @description Filter: expirationDate greater than or equal to */
                expirationDate__gte?: string;
                /** @description Filter: expirationDate is empty (null, or an empty string) for true, isn't for false */
                expirationDate__empty?: boolean;
            };
            header?: never;
            path: {
                /** @description Rule ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    Link: components["headers"]["Link"];
                    "X-Total-Count": components["headers"]["X-Total-Count"];
                    "Content-Disposition": components["headers"]["Content-Disposition"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ListResponseExemption"];
                    "application/xml": components["schemas"]["ListResponseExemption"];
                    "application/yaml": components["schemas"]["ListResponseExemption"];
                    "text/csv": string;
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": string;
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            404: components["responses"]["NotFound"];
        };
    };
    replaceExemptions: {
        parameters: {
            query?: {
                /** @description View of the items: brief (the declared schema), or full (all the properties of the object) */
                view?: components["parameters"]["ListView"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["ExemptionExpand"][];
            };
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description Rule ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["ExemptionsRequest"];
                "application/xml": components["schemas"]["ExemptionsRequest"];
                "application/yaml": components["schemas"]["ExemptionsRequest"];
            };
        };
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ListResponseExemption"];
                    "application/xml": components["schemas"]["ListResponseExemption"];
                    "application/yaml": components["schemas"]["ListResponseExemption"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    testRule: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["RuleTestRequest"];
                "application/xml": components["schemas"]["RuleTestRequest"];
                "application/yaml": components["schemas"]["RuleTestRequest"];
            };
        };
        responses: {
            /** @description OK */
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["RuleTestResult"];
                    "application/xml": components["schemas"]["RuleTestResult"];
                    "application/yaml": components["schemas"]["RuleTestResult"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
        };
    };
    listSoftwareRules: {
        parameters: {
            query?: {
                /** @description Position to continue the list from: the cursor of the next link of the previous page (opaque); only the limit and the selection parameters can change from a page to the next one */
                cursor?: components["parameters"]["Cursor"];
                /** @description Number of items of the page (0: all the items); by default, the page size of the server (100 unless configured otherwise) */
                limit?: components["parameters"]["Limit"];
                /** @description Sort fields, comma-separated, - for a descending order */
                sort?: ("id" | "-id" | "priority" | "-priority" | "driver" | "-driver" | "family" | "-family" | "softwareVersion" | "-softwareVersion" | "partNumber" | "-partNumber" | "level" | "-level")[];
                /** @description Free text search; fields: family, softwareVersion, partNumber */
                q?: string;
                /** @description true to count the matching items (in count; not counted by default) */
                count?: components["parameters"]["Count"];
                /** @description View of the items: brief (the declared schema), or full (all the properties of the object) */
                view?: components["parameters"]["ListView"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["SoftwareRuleExpand"][];
                /** @description Filter: id equal to */
                id?: number[];
                /** @description Filter: id not equal to */
                id__n?: number[];
                /** @description Filter: id lower than */
                id__lt?: number;
                /** @description Filter: id lower than or equal to */
                id__lte?: number;
                /** @description Filter: id greater than */
                id__gt?: number;
                /** @description Filter: id greater than or equal to */
                id__gte?: number;
                /** @description Filter: priority equal to */
                priority?: number[];
                /** @description Filter: priority not equal to */
                priority__n?: number[];
                /** @description Filter: priority lower than */
                priority__lt?: number;
                /** @description Filter: priority lower than or equal to */
                priority__lte?: number;
                /** @description Filter: priority greater than */
                priority__gt?: number;
                /** @description Filter: priority greater than or equal to */
                priority__gte?: number;
                /** @description Filter: priority is empty (null, or an empty string) for true, isn't for false */
                priority__empty?: boolean;
                /** @description Filter: targetGroup equal to */
                targetGroup?: number[];
                /** @description Filter: targetGroup not equal to */
                targetGroup__n?: number[];
                /** @description Filter: targetGroup is empty (null, or an empty string) for true, isn't for false */
                targetGroup__empty?: boolean;
                /** @description Filter: driver equal to */
                driver?: string[];
                /** @description Filter: driver not equal to */
                driver__n?: string[];
                /** @description Filter: driver equal to, ignoring the case */
                driver__ie?: string[];
                /** @description Filter: driver not equal to, ignoring the case */
                driver__nie?: string[];
                /** @description Filter: driver contains, ignoring the case */
                driver__ic?: string[];
                /** @description Filter: driver doesn't contain, ignoring the case */
                driver__nic?: string[];
                /** @description Filter: driver starts with, ignoring the case */
                driver__isw?: string[];
                /** @description Filter: driver doesn't start with, ignoring the case */
                driver__nisw?: string[];
                /** @description Filter: driver ends with, ignoring the case */
                driver__iew?: string[];
                /** @description Filter: driver doesn't end with, ignoring the case */
                driver__niew?: string[];
                /** @description Filter: driver matches the (POSIX) regular expression */
                driver__regex?: string[];
                /** @description Filter: driver matches the (POSIX) regular expression, ignoring the case */
                driver__iregex?: string[];
                /** @description Filter: driver is empty (null, or an empty string) for true, isn't for false */
                driver__empty?: boolean;
                /** @description Filter: family equal to */
                family?: string[];
                /** @description Filter: family not equal to */
                family__n?: string[];
                /** @description Filter: family equal to, ignoring the case */
                family__ie?: string[];
                /** @description Filter: family not equal to, ignoring the case */
                family__nie?: string[];
                /** @description Filter: family contains, ignoring the case */
                family__ic?: string[];
                /** @description Filter: family doesn't contain, ignoring the case */
                family__nic?: string[];
                /** @description Filter: family starts with, ignoring the case */
                family__isw?: string[];
                /** @description Filter: family doesn't start with, ignoring the case */
                family__nisw?: string[];
                /** @description Filter: family ends with, ignoring the case */
                family__iew?: string[];
                /** @description Filter: family doesn't end with, ignoring the case */
                family__niew?: string[];
                /** @description Filter: family matches the (POSIX) regular expression */
                family__regex?: string[];
                /** @description Filter: family matches the (POSIX) regular expression, ignoring the case */
                family__iregex?: string[];
                /** @description Filter: family is empty (null, or an empty string) for true, isn't for false */
                family__empty?: boolean;
                /** @description Filter: familyRegExp equal to */
                familyRegExp?: boolean[];
                /** @description Filter: softwareVersion equal to */
                softwareVersion?: string[];
                /** @description Filter: softwareVersion not equal to */
                softwareVersion__n?: string[];
                /** @description Filter: softwareVersion equal to, ignoring the case */
                softwareVersion__ie?: string[];
                /** @description Filter: softwareVersion not equal to, ignoring the case */
                softwareVersion__nie?: string[];
                /** @description Filter: softwareVersion contains, ignoring the case */
                softwareVersion__ic?: string[];
                /** @description Filter: softwareVersion doesn't contain, ignoring the case */
                softwareVersion__nic?: string[];
                /** @description Filter: softwareVersion starts with, ignoring the case */
                softwareVersion__isw?: string[];
                /** @description Filter: softwareVersion doesn't start with, ignoring the case */
                softwareVersion__nisw?: string[];
                /** @description Filter: softwareVersion ends with, ignoring the case */
                softwareVersion__iew?: string[];
                /** @description Filter: softwareVersion doesn't end with, ignoring the case */
                softwareVersion__niew?: string[];
                /** @description Filter: softwareVersion matches the (POSIX) regular expression */
                softwareVersion__regex?: string[];
                /** @description Filter: softwareVersion matches the (POSIX) regular expression, ignoring the case */
                softwareVersion__iregex?: string[];
                /** @description Filter: softwareVersion is empty (null, or an empty string) for true, isn't for false */
                softwareVersion__empty?: boolean;
                /** @description Filter: softwareVersionRegExp equal to */
                softwareVersionRegExp?: boolean[];
                /** @description Filter: partNumber equal to */
                partNumber?: string[];
                /** @description Filter: partNumber not equal to */
                partNumber__n?: string[];
                /** @description Filter: partNumber equal to, ignoring the case */
                partNumber__ie?: string[];
                /** @description Filter: partNumber not equal to, ignoring the case */
                partNumber__nie?: string[];
                /** @description Filter: partNumber contains, ignoring the case */
                partNumber__ic?: string[];
                /** @description Filter: partNumber doesn't contain, ignoring the case */
                partNumber__nic?: string[];
                /** @description Filter: partNumber starts with, ignoring the case */
                partNumber__isw?: string[];
                /** @description Filter: partNumber doesn't start with, ignoring the case */
                partNumber__nisw?: string[];
                /** @description Filter: partNumber ends with, ignoring the case */
                partNumber__iew?: string[];
                /** @description Filter: partNumber doesn't end with, ignoring the case */
                partNumber__niew?: string[];
                /** @description Filter: partNumber matches the (POSIX) regular expression */
                partNumber__regex?: string[];
                /** @description Filter: partNumber matches the (POSIX) regular expression, ignoring the case */
                partNumber__iregex?: string[];
                /** @description Filter: partNumber is empty (null, or an empty string) for true, isn't for false */
                partNumber__empty?: boolean;
                /** @description Filter: partNumberRegExp equal to */
                partNumberRegExp?: boolean[];
                /** @description Filter: level equal to */
                level?: ("GOLD" | "SILVER" | "BRONZE" | "UNKNOWN")[];
                /** @description Filter: level not equal to */
                level__n?: ("GOLD" | "SILVER" | "BRONZE" | "UNKNOWN")[];
                /** @description Filter: level is empty (null, or an empty string) for true, isn't for false */
                level__empty?: boolean;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    Link: components["headers"]["Link"];
                    "X-Total-Count": components["headers"]["X-Total-Count"];
                    "Content-Disposition": components["headers"]["Content-Disposition"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ListResponseSoftwareRule"];
                    "application/xml": components["schemas"]["ListResponseSoftwareRule"];
                    "application/yaml": components["schemas"]["ListResponseSoftwareRule"];
                    "text/csv": string;
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": string;
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
        };
    };
    createSoftwareRule: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["SoftwareRuleExpand"][];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["SoftwareRuleRequest"];
                "application/xml": components["schemas"]["SoftwareRuleRequest"];
                "application/yaml": components["schemas"]["SoftwareRuleRequest"];
            };
        };
        responses: {
            /** @description Created (Location: the new object) */
            201: {
                headers: {
                    Location: components["headers"]["Location"];
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["SoftwareRule"];
                    "application/xml": components["schemas"]["SoftwareRule"];
                    "application/yaml": components["schemas"]["SoftwareRule"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            409: components["responses"]["Conflict"];
        };
    };
    getSoftwareRule: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["SoftwareRuleExpand"][];
            };
            header?: never;
            path: {
                /** @description Software rule ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["SoftwareRule"];
                    "application/xml": components["schemas"]["SoftwareRule"];
                    "application/yaml": components["schemas"]["SoftwareRule"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            404: components["responses"]["NotFound"];
        };
    };
    replaceSoftwareRule: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["SoftwareRuleExpand"][];
            };
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description Software rule ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["SoftwareRuleRequest"];
                "application/xml": components["schemas"]["SoftwareRuleRequest"];
                "application/yaml": components["schemas"]["SoftwareRuleRequest"];
            };
        };
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["SoftwareRule"];
                    "application/xml": components["schemas"]["SoftwareRule"];
                    "application/yaml": components["schemas"]["SoftwareRule"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    deleteSoftwareRule: {
        parameters: {
            query?: never;
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description Software rule ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description No content */
            204: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    updateSoftwareRule: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["SoftwareRuleExpand"][];
            };
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description Software rule ID */
                id: number;
            };
            cookie?: never;
        };
        /** @description The properties to change */
        requestBody: {
            content: {
                "application/merge-patch+json": components["schemas"]["SoftwareRulePatch"];
                "application/json": components["schemas"]["SoftwareRulePatch"];
                "application/xml": components["schemas"]["SoftwareRulePatch"];
                "application/yaml": components["schemas"]["SoftwareRulePatch"];
            };
        };
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["SoftwareRule"];
                    "application/xml": components["schemas"]["SoftwareRule"];
                    "application/yaml": components["schemas"]["SoftwareRule"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    getConfig: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["ConfigExpand"][];
            };
            header?: never;
            path: {
                /** @description Configuration ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Config"];
                    "application/xml": components["schemas"]["Config"];
                    "application/yaml": components["schemas"]["Config"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            404: components["responses"]["NotFound"];
        };
    };
    getConfigDiff: {
        parameters: {
            query?: {
                /** @description ID of the configuration to compare with (the original one) */
                with?: number;
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["ConfigDiffExpand"][];
            };
            header?: never;
            path: {
                /** @description Configuration ID (the revised one) */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ConfigDiff"];
                    "application/xml": components["schemas"]["ConfigDiff"];
                    "application/yaml": components["schemas"]["ConfigDiff"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            404: components["responses"]["NotFound"];
        };
    };
    getConfigItem: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                /** @description Configuration ID */
                id: number;
                /** @description Name of the item (an attribute of the configuration) */
                item: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    "Content-Disposition": components["headers"]["Content-Disposition"];
                    [name: string]: unknown;
                };
                content: {
                    "text/plain": string;
                    "application/octet-stream": string;
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            404: components["responses"]["NotFound"];
        };
    };
    getConfigStats: {
        parameters: {
            query?: {
                /** @description Free text search (as in the list) */
                q?: string;
                /** @description Fields to count by (up to two), comma-separated */
                groupBy?: ("device" | "author")[];
                /** @description Size of the time buckets */
                interval?: components["parameters"]["StatsInterval"];
                /** @description Date field of the time buckets */
                on?: "changeDate";
                /** @description Start of the range (included) */
                from?: components["parameters"]["StatsFrom"];
                /** @description End of the range (excluded) */
                to?: components["parameters"]["StatsTo"];
                /** @description Time zone of the buckets (IANA name, UTC by default) */
                timeZone?: components["parameters"]["StatsTimeZone"];
                /** @description Filter: id equal to */
                id?: number[];
                /** @description Filter: id not equal to */
                id__n?: number[];
                /** @description Filter: id lower than */
                id__lt?: number;
                /** @description Filter: id lower than or equal to */
                id__lte?: number;
                /** @description Filter: id greater than */
                id__gt?: number;
                /** @description Filter: id greater than or equal to */
                id__gte?: number;
                /** @description Filter: device equal to */
                device?: number[];
                /** @description Filter: device not equal to */
                device__n?: number[];
                /** @description Filter: device is empty (null, or an empty string) for true, isn't for false */
                device__empty?: boolean;
                /** @description Filter: changeDate equal to */
                changeDate?: string[];
                /** @description Filter: changeDate not equal to */
                changeDate__n?: string[];
                /** @description Filter: changeDate lower than */
                changeDate__lt?: string;
                /** @description Filter: changeDate lower than or equal to */
                changeDate__lte?: string;
                /** @description Filter: changeDate greater than */
                changeDate__gt?: string;
                /** @description Filter: changeDate greater than or equal to */
                changeDate__gte?: string;
                /** @description Filter: changeDate is empty (null, or an empty string) for true, isn't for false */
                changeDate__empty?: boolean;
                /** @description Filter: author equal to */
                author?: string[];
                /** @description Filter: author not equal to */
                author__n?: string[];
                /** @description Filter: author equal to, ignoring the case */
                author__ie?: string[];
                /** @description Filter: author not equal to, ignoring the case */
                author__nie?: string[];
                /** @description Filter: author contains, ignoring the case */
                author__ic?: string[];
                /** @description Filter: author doesn't contain, ignoring the case */
                author__nic?: string[];
                /** @description Filter: author starts with, ignoring the case */
                author__isw?: string[];
                /** @description Filter: author doesn't start with, ignoring the case */
                author__nisw?: string[];
                /** @description Filter: author ends with, ignoring the case */
                author__iew?: string[];
                /** @description Filter: author doesn't end with, ignoring the case */
                author__niew?: string[];
                /** @description Filter: author matches the (POSIX) regular expression */
                author__regex?: string[];
                /** @description Filter: author matches the (POSIX) regular expression, ignoring the case */
                author__iregex?: string[];
                /** @description Filter: author is empty (null, or an empty string) for true, isn't for false */
                author__empty?: boolean;
                /** @description Filter: mgmtDomain equal to */
                mgmtDomain?: number[];
                /** @description Filter: mgmtDomain not equal to */
                mgmtDomain__n?: number[];
                /** @description Filter: group equal to */
                group?: number[];
                /** @description Filter: group not equal to */
                group__n?: number[];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Stats"];
                    "application/xml": components["schemas"]["Stats"];
                    "application/yaml": components["schemas"]["Stats"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
        };
    };
    listConfigs: {
        parameters: {
            query?: {
                /** @description Position to continue the list from: the cursor of the next link of the previous page (opaque); only the limit and the selection parameters can change from a page to the next one */
                cursor?: components["parameters"]["Cursor"];
                /** @description Number of items of the page (0: all the items); by default, the page size of the server (100 unless configured otherwise) */
                limit?: components["parameters"]["Limit"];
                /** @description Sort fields, comma-separated, - for a descending order */
                sort?: ("id" | "-id" | "changeDate" | "-changeDate" | "author" | "-author")[];
                /** @description Free text search; fields: author */
                q?: string;
                /** @description true to count the matching items (in count; not counted by default) */
                count?: components["parameters"]["Count"];
                /** @description View of the items: brief (the declared schema), or full (all the properties of the object) */
                view?: components["parameters"]["ListView"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["ConfigExpand"][];
                /** @description Filter: id equal to */
                id?: number[];
                /** @description Filter: id not equal to */
                id__n?: number[];
                /** @description Filter: id lower than */
                id__lt?: number;
                /** @description Filter: id lower than or equal to */
                id__lte?: number;
                /** @description Filter: id greater than */
                id__gt?: number;
                /** @description Filter: id greater than or equal to */
                id__gte?: number;
                /** @description Filter: device equal to */
                device?: number[];
                /** @description Filter: device not equal to */
                device__n?: number[];
                /** @description Filter: device is empty (null, or an empty string) for true, isn't for false */
                device__empty?: boolean;
                /** @description Filter: changeDate equal to */
                changeDate?: string[];
                /** @description Filter: changeDate not equal to */
                changeDate__n?: string[];
                /** @description Filter: changeDate lower than */
                changeDate__lt?: string;
                /** @description Filter: changeDate lower than or equal to */
                changeDate__lte?: string;
                /** @description Filter: changeDate greater than */
                changeDate__gt?: string;
                /** @description Filter: changeDate greater than or equal to */
                changeDate__gte?: string;
                /** @description Filter: changeDate is empty (null, or an empty string) for true, isn't for false */
                changeDate__empty?: boolean;
                /** @description Filter: author equal to */
                author?: string[];
                /** @description Filter: author not equal to */
                author__n?: string[];
                /** @description Filter: author equal to, ignoring the case */
                author__ie?: string[];
                /** @description Filter: author not equal to, ignoring the case */
                author__nie?: string[];
                /** @description Filter: author contains, ignoring the case */
                author__ic?: string[];
                /** @description Filter: author doesn't contain, ignoring the case */
                author__nic?: string[];
                /** @description Filter: author starts with, ignoring the case */
                author__isw?: string[];
                /** @description Filter: author doesn't start with, ignoring the case */
                author__nisw?: string[];
                /** @description Filter: author ends with, ignoring the case */
                author__iew?: string[];
                /** @description Filter: author doesn't end with, ignoring the case */
                author__niew?: string[];
                /** @description Filter: author matches the (POSIX) regular expression */
                author__regex?: string[];
                /** @description Filter: author matches the (POSIX) regular expression, ignoring the case */
                author__iregex?: string[];
                /** @description Filter: author is empty (null, or an empty string) for true, isn't for false */
                author__empty?: boolean;
                /** @description Filter: mgmtDomain equal to */
                mgmtDomain?: number[];
                /** @description Filter: mgmtDomain not equal to */
                mgmtDomain__n?: number[];
                /** @description Filter: group equal to */
                group?: number[];
                /** @description Filter: group not equal to */
                group__n?: number[];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    Link: components["headers"]["Link"];
                    "X-Total-Count": components["headers"]["X-Total-Count"];
                    "Content-Disposition": components["headers"]["Content-Disposition"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ListResponseConfig"];
                    "application/xml": components["schemas"]["ListResponseConfig"];
                    "application/yaml": components["schemas"]["ListResponseConfig"];
                    "text/csv": string;
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": string;
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
        };
    };
    listDeviceConfigs: {
        parameters: {
            query?: {
                /** @description Position to continue the list from: the cursor of the next link of the previous page (opaque); only the limit and the selection parameters can change from a page to the next one */
                cursor?: components["parameters"]["Cursor"];
                /** @description Number of items of the page (0: all the items); by default, the page size of the server (100 unless configured otherwise) */
                limit?: components["parameters"]["Limit"];
                /** @description Sort fields, comma-separated, - for a descending order */
                sort?: ("id" | "-id" | "changeDate" | "-changeDate" | "author" | "-author")[];
                /** @description Free text search; fields: author */
                q?: string;
                /** @description true to count the matching items (in count; not counted by default) */
                count?: components["parameters"]["Count"];
                /** @description View of the items: brief (the declared schema), or full (all the properties of the object) */
                view?: components["parameters"]["ListView"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["ConfigExpand"][];
                /** @description Filter: id equal to */
                id?: number[];
                /** @description Filter: id not equal to */
                id__n?: number[];
                /** @description Filter: id lower than */
                id__lt?: number;
                /** @description Filter: id lower than or equal to */
                id__lte?: number;
                /** @description Filter: id greater than */
                id__gt?: number;
                /** @description Filter: id greater than or equal to */
                id__gte?: number;
                /** @description Filter: changeDate equal to */
                changeDate?: string[];
                /** @description Filter: changeDate not equal to */
                changeDate__n?: string[];
                /** @description Filter: changeDate lower than */
                changeDate__lt?: string;
                /** @description Filter: changeDate lower than or equal to */
                changeDate__lte?: string;
                /** @description Filter: changeDate greater than */
                changeDate__gt?: string;
                /** @description Filter: changeDate greater than or equal to */
                changeDate__gte?: string;
                /** @description Filter: changeDate is empty (null, or an empty string) for true, isn't for false */
                changeDate__empty?: boolean;
                /** @description Filter: author equal to */
                author?: string[];
                /** @description Filter: author not equal to */
                author__n?: string[];
                /** @description Filter: author equal to, ignoring the case */
                author__ie?: string[];
                /** @description Filter: author not equal to, ignoring the case */
                author__nie?: string[];
                /** @description Filter: author contains, ignoring the case */
                author__ic?: string[];
                /** @description Filter: author doesn't contain, ignoring the case */
                author__nic?: string[];
                /** @description Filter: author starts with, ignoring the case */
                author__isw?: string[];
                /** @description Filter: author doesn't start with, ignoring the case */
                author__nisw?: string[];
                /** @description Filter: author ends with, ignoring the case */
                author__iew?: string[];
                /** @description Filter: author doesn't end with, ignoring the case */
                author__niew?: string[];
                /** @description Filter: author matches the (POSIX) regular expression */
                author__regex?: string[];
                /** @description Filter: author matches the (POSIX) regular expression, ignoring the case */
                author__iregex?: string[];
                /** @description Filter: author is empty (null, or an empty string) for true, isn't for false */
                author__empty?: boolean;
                /** @description Filter: mgmtDomain equal to */
                mgmtDomain?: number[];
                /** @description Filter: mgmtDomain not equal to */
                mgmtDomain__n?: number[];
                /** @description Filter: group equal to */
                group?: number[];
                /** @description Filter: group not equal to */
                group__n?: number[];
            };
            header?: never;
            path: {
                /** @description Device ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    Link: components["headers"]["Link"];
                    "X-Total-Count": components["headers"]["X-Total-Count"];
                    "Content-Disposition": components["headers"]["Content-Disposition"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ListResponseConfig"];
                    "application/xml": components["schemas"]["ListResponseConfig"];
                    "application/yaml": components["schemas"]["ListResponseConfig"];
                    "text/csv": string;
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": string;
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            404: components["responses"]["NotFound"];
        };
    };
    listCredentialSets: {
        parameters: {
            query?: {
                /** @description Position to continue the list from: the cursor of the next link of the previous page (opaque); only the limit and the selection parameters can change from a page to the next one */
                cursor?: components["parameters"]["Cursor"];
                /** @description Number of items of the page (0: all the items); by default, the page size of the server (100 unless configured otherwise) */
                limit?: components["parameters"]["Limit"];
                /** @description Sort fields, comma-separated, - for a descending order */
                sort?: ("id" | "-id" | "name" | "-name" | "type" | "-type" | "username" | "-username" | "changeDate" | "-changeDate")[];
                /** @description Free text search; fields: name, username */
                q?: string;
                /** @description true to count the matching items (in count; not counted by default) */
                count?: components["parameters"]["Count"];
                /** @description View of the items: brief (the declared schema), or full (all the properties of the object) */
                view?: components["parameters"]["ListView"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["CredentialSetExpand"][];
                /** @description Filter: id equal to */
                id?: number[];
                /** @description Filter: id not equal to */
                id__n?: number[];
                /** @description Filter: id lower than */
                id__lt?: number;
                /** @description Filter: id lower than or equal to */
                id__lte?: number;
                /** @description Filter: id greater than */
                id__gt?: number;
                /** @description Filter: id greater than or equal to */
                id__gte?: number;
                /** @description Filter: name equal to */
                name?: string[];
                /** @description Filter: name not equal to */
                name__n?: string[];
                /** @description Filter: name equal to, ignoring the case */
                name__ie?: string[];
                /** @description Filter: name not equal to, ignoring the case */
                name__nie?: string[];
                /** @description Filter: name contains, ignoring the case */
                name__ic?: string[];
                /** @description Filter: name doesn't contain, ignoring the case */
                name__nic?: string[];
                /** @description Filter: name starts with, ignoring the case */
                name__isw?: string[];
                /** @description Filter: name doesn't start with, ignoring the case */
                name__nisw?: string[];
                /** @description Filter: name ends with, ignoring the case */
                name__iew?: string[];
                /** @description Filter: name doesn't end with, ignoring the case */
                name__niew?: string[];
                /** @description Filter: name matches the (POSIX) regular expression */
                name__regex?: string[];
                /** @description Filter: name matches the (POSIX) regular expression, ignoring the case */
                name__iregex?: string[];
                /** @description Filter: name is empty (null, or an empty string) for true, isn't for false */
                name__empty?: boolean;
                /** @description Filter: type equal to */
                type?: ("HTTP" | "SNMP_V1" | "SNMP_V2C" | "SNMP_V3" | "SSH" | "SSH_KEY" | "TELNET")[];
                /** @description Filter: type not equal to */
                type__n?: ("HTTP" | "SNMP_V1" | "SNMP_V2C" | "SNMP_V3" | "SSH" | "SSH_KEY" | "TELNET")[];
                /** @description Filter: type is empty (null, or an empty string) for true, isn't for false */
                type__empty?: boolean;
                /** @description Filter: mgmtDomain equal to */
                mgmtDomain?: number[];
                /** @description Filter: mgmtDomain not equal to */
                mgmtDomain__n?: number[];
                /** @description Filter: mgmtDomain is empty (null, or an empty string) for true, isn't for false */
                mgmtDomain__empty?: boolean;
                /** @description Filter: deviceSpecific equal to */
                deviceSpecific?: boolean[];
                /** @description Filter: username equal to */
                username?: string[];
                /** @description Filter: username not equal to */
                username__n?: string[];
                /** @description Filter: username equal to, ignoring the case */
                username__ie?: string[];
                /** @description Filter: username not equal to, ignoring the case */
                username__nie?: string[];
                /** @description Filter: username contains, ignoring the case */
                username__ic?: string[];
                /** @description Filter: username doesn't contain, ignoring the case */
                username__nic?: string[];
                /** @description Filter: username starts with, ignoring the case */
                username__isw?: string[];
                /** @description Filter: username doesn't start with, ignoring the case */
                username__nisw?: string[];
                /** @description Filter: username ends with, ignoring the case */
                username__iew?: string[];
                /** @description Filter: username doesn't end with, ignoring the case */
                username__niew?: string[];
                /** @description Filter: username matches the (POSIX) regular expression */
                username__regex?: string[];
                /** @description Filter: username matches the (POSIX) regular expression, ignoring the case */
                username__iregex?: string[];
                /** @description Filter: username is empty (null, or an empty string) for true, isn't for false */
                username__empty?: boolean;
                /** @description Filter: changeDate equal to */
                changeDate?: string[];
                /** @description Filter: changeDate not equal to */
                changeDate__n?: string[];
                /** @description Filter: changeDate lower than */
                changeDate__lt?: string;
                /** @description Filter: changeDate lower than or equal to */
                changeDate__lte?: string;
                /** @description Filter: changeDate greater than */
                changeDate__gt?: string;
                /** @description Filter: changeDate greater than or equal to */
                changeDate__gte?: string;
                /** @description Filter: changeDate is empty (null, or an empty string) for true, isn't for false */
                changeDate__empty?: boolean;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    Link: components["headers"]["Link"];
                    "X-Total-Count": components["headers"]["X-Total-Count"];
                    "Content-Disposition": components["headers"]["Content-Disposition"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ListResponseCredentialSet"];
                    "application/xml": components["schemas"]["ListResponseCredentialSet"];
                    "application/yaml": components["schemas"]["ListResponseCredentialSet"];
                    "text/csv": string;
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": string;
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
        };
    };
    createCredentialSet: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["CredentialSetExpand"][];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["CredentialSetRequest"];
                "application/xml": components["schemas"]["CredentialSetRequest"];
                "application/yaml": components["schemas"]["CredentialSetRequest"];
            };
        };
        responses: {
            /** @description Created (Location: the new object) */
            201: {
                headers: {
                    Location: components["headers"]["Location"];
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["CredentialSet"];
                    "application/xml": components["schemas"]["CredentialSet"];
                    "application/yaml": components["schemas"]["CredentialSet"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            409: components["responses"]["Conflict"];
        };
    };
    getCredentialSet: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["CredentialSetExpand"][];
            };
            header?: never;
            path: {
                /** @description Credential set ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["CredentialSet"];
                    "application/xml": components["schemas"]["CredentialSet"];
                    "application/yaml": components["schemas"]["CredentialSet"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            404: components["responses"]["NotFound"];
        };
    };
    replaceCredentialSet: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["CredentialSetExpand"][];
            };
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description Credential set ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["CredentialSetRequest"];
                "application/xml": components["schemas"]["CredentialSetRequest"];
                "application/yaml": components["schemas"]["CredentialSetRequest"];
            };
        };
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["CredentialSet"];
                    "application/xml": components["schemas"]["CredentialSet"];
                    "application/yaml": components["schemas"]["CredentialSet"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    deleteCredentialSet: {
        parameters: {
            query?: never;
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description Credential set ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description No content */
            204: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    updateCredentialSet: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["CredentialSetExpand"][];
            };
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description Credential set ID */
                id: number;
            };
            cookie?: never;
        };
        /** @description The properties to change */
        requestBody: {
            content: {
                "application/merge-patch+json": components["schemas"]["CredentialSetPatch"];
                "application/json": components["schemas"]["CredentialSetPatch"];
                "application/xml": components["schemas"]["CredentialSetPatch"];
                "application/yaml": components["schemas"]["CredentialSetPatch"];
            };
        };
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["CredentialSet"];
                    "application/xml": components["schemas"]["CredentialSet"];
                    "application/yaml": components["schemas"]["CredentialSet"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    listDeviceDrivers: {
        parameters: {
            query?: {
                /** @description Position to continue the list from: the cursor of the next link of the previous page (opaque); only the limit and the selection parameters can change from a page to the next one */
                cursor?: components["parameters"]["Cursor"];
                /** @description Number of items of the page (0: all the items); by default, the page size of the server (100 unless configured otherwise) */
                limit?: components["parameters"]["Limit"];
                /** @description Sort fields, comma-separated, - for a descending order */
                sort?: ("name" | "-name" | "description" | "-description" | "author" | "-author" | "version" | "-version" | "priority" | "-priority")[];
                /** @description Free text search; fields: name, description, author */
                q?: string;
                /** @description true to count the matching items (in count; not counted by default) */
                count?: components["parameters"]["Count"];
                /** @description View of the items: brief (the declared schema), or full (all the properties of the object) */
                view?: components["parameters"]["ListView"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description Filter: name equal to */
                name?: string[];
                /** @description Filter: name not equal to */
                name__n?: string[];
                /** @description Filter: name equal to, ignoring the case */
                name__ie?: string[];
                /** @description Filter: name not equal to, ignoring the case */
                name__nie?: string[];
                /** @description Filter: name contains, ignoring the case */
                name__ic?: string[];
                /** @description Filter: name doesn't contain, ignoring the case */
                name__nic?: string[];
                /** @description Filter: name starts with, ignoring the case */
                name__isw?: string[];
                /** @description Filter: name doesn't start with, ignoring the case */
                name__nisw?: string[];
                /** @description Filter: name ends with, ignoring the case */
                name__iew?: string[];
                /** @description Filter: name doesn't end with, ignoring the case */
                name__niew?: string[];
                /** @description Filter: description equal to */
                description?: string[];
                /** @description Filter: description not equal to */
                description__n?: string[];
                /** @description Filter: description equal to, ignoring the case */
                description__ie?: string[];
                /** @description Filter: description not equal to, ignoring the case */
                description__nie?: string[];
                /** @description Filter: description contains, ignoring the case */
                description__ic?: string[];
                /** @description Filter: description doesn't contain, ignoring the case */
                description__nic?: string[];
                /** @description Filter: description starts with, ignoring the case */
                description__isw?: string[];
                /** @description Filter: description doesn't start with, ignoring the case */
                description__nisw?: string[];
                /** @description Filter: description ends with, ignoring the case */
                description__iew?: string[];
                /** @description Filter: description doesn't end with, ignoring the case */
                description__niew?: string[];
                /** @description Filter: author equal to */
                author?: string[];
                /** @description Filter: author not equal to */
                author__n?: string[];
                /** @description Filter: author equal to, ignoring the case */
                author__ie?: string[];
                /** @description Filter: author not equal to, ignoring the case */
                author__nie?: string[];
                /** @description Filter: author contains, ignoring the case */
                author__ic?: string[];
                /** @description Filter: author doesn't contain, ignoring the case */
                author__nic?: string[];
                /** @description Filter: author starts with, ignoring the case */
                author__isw?: string[];
                /** @description Filter: author doesn't start with, ignoring the case */
                author__nisw?: string[];
                /** @description Filter: author ends with, ignoring the case */
                author__iew?: string[];
                /** @description Filter: author doesn't end with, ignoring the case */
                author__niew?: string[];
                /** @description Filter: version equal to */
                version?: string[];
                /** @description Filter: version not equal to */
                version__n?: string[];
                /** @description Filter: version equal to, ignoring the case */
                version__ie?: string[];
                /** @description Filter: version not equal to, ignoring the case */
                version__nie?: string[];
                /** @description Filter: version contains, ignoring the case */
                version__ic?: string[];
                /** @description Filter: version doesn't contain, ignoring the case */
                version__nic?: string[];
                /** @description Filter: version starts with, ignoring the case */
                version__isw?: string[];
                /** @description Filter: version doesn't start with, ignoring the case */
                version__nisw?: string[];
                /** @description Filter: version ends with, ignoring the case */
                version__iew?: string[];
                /** @description Filter: version doesn't end with, ignoring the case */
                version__niew?: string[];
                /** @description Filter: priority equal to */
                priority?: number[];
                /** @description Filter: priority not equal to */
                priority__n?: number[];
                /** @description Filter: priority lower than */
                priority__lt?: number;
                /** @description Filter: priority lower than or equal to */
                priority__lte?: number;
                /** @description Filter: priority greater than */
                priority__gt?: number;
                /** @description Filter: priority greater than or equal to */
                priority__gte?: number;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    Link: components["headers"]["Link"];
                    "X-Total-Count": components["headers"]["X-Total-Count"];
                    "Content-Disposition": components["headers"]["Content-Disposition"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ListResponseDeviceDriver"];
                    "application/xml": components["schemas"]["ListResponseDeviceDriver"];
                    "application/yaml": components["schemas"]["ListResponseDeviceDriver"];
                    "text/csv": string;
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": string;
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
        };
    };
    reloadDeviceDrivers: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description No content */
            204: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            409: components["responses"]["Conflict"];
        };
    };
    listDeviceFamilies: {
        parameters: {
            query?: {
                /** @description Position to continue the list from: the cursor of the next link of the previous page (opaque); only the limit and the selection parameters can change from a page to the next one */
                cursor?: components["parameters"]["Cursor"];
                /** @description Number of items of the page (0: all the items); by default, the page size of the server (100 unless configured otherwise) */
                limit?: components["parameters"]["Limit"];
                /** @description Sort fields, comma-separated, - for a descending order */
                sort?: ("driver" | "-driver" | "family" | "-family" | "deviceCount" | "-deviceCount")[];
                /** @description Free text search; fields: driver, family */
                q?: string;
                /** @description true to count the matching items (in count; not counted by default) */
                count?: components["parameters"]["Count"];
                /** @description View of the items: brief (the declared schema), or full (all the properties of the object) */
                view?: components["parameters"]["ListView"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["DeviceFamilyExpand"][];
                /** @description Filter: driver equal to */
                driver?: string[];
                /** @description Filter: driver not equal to */
                driver__n?: string[];
                /** @description Filter: driver equal to, ignoring the case */
                driver__ie?: string[];
                /** @description Filter: driver not equal to, ignoring the case */
                driver__nie?: string[];
                /** @description Filter: driver contains, ignoring the case */
                driver__ic?: string[];
                /** @description Filter: driver doesn't contain, ignoring the case */
                driver__nic?: string[];
                /** @description Filter: driver starts with, ignoring the case */
                driver__isw?: string[];
                /** @description Filter: driver doesn't start with, ignoring the case */
                driver__nisw?: string[];
                /** @description Filter: driver ends with, ignoring the case */
                driver__iew?: string[];
                /** @description Filter: driver doesn't end with, ignoring the case */
                driver__niew?: string[];
                /** @description Filter: family equal to */
                family?: string[];
                /** @description Filter: family not equal to */
                family__n?: string[];
                /** @description Filter: family equal to, ignoring the case */
                family__ie?: string[];
                /** @description Filter: family not equal to, ignoring the case */
                family__nie?: string[];
                /** @description Filter: family contains, ignoring the case */
                family__ic?: string[];
                /** @description Filter: family doesn't contain, ignoring the case */
                family__nic?: string[];
                /** @description Filter: family starts with, ignoring the case */
                family__isw?: string[];
                /** @description Filter: family doesn't start with, ignoring the case */
                family__nisw?: string[];
                /** @description Filter: family ends with, ignoring the case */
                family__iew?: string[];
                /** @description Filter: family doesn't end with, ignoring the case */
                family__niew?: string[];
                /** @description Filter: deviceCount equal to */
                deviceCount?: number[];
                /** @description Filter: deviceCount not equal to */
                deviceCount__n?: number[];
                /** @description Filter: deviceCount lower than */
                deviceCount__lt?: number;
                /** @description Filter: deviceCount lower than or equal to */
                deviceCount__lte?: number;
                /** @description Filter: deviceCount greater than */
                deviceCount__gt?: number;
                /** @description Filter: deviceCount greater than or equal to */
                deviceCount__gte?: number;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    Link: components["headers"]["Link"];
                    "X-Total-Count": components["headers"]["X-Total-Count"];
                    "Content-Disposition": components["headers"]["Content-Disposition"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ListResponseDeviceFamily"];
                    "application/xml": components["schemas"]["ListResponseDeviceFamily"];
                    "application/yaml": components["schemas"]["ListResponseDeviceFamily"];
                    "text/csv": string;
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": string;
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
        };
    };
    listDeviceInterfaces: {
        parameters: {
            query?: {
                /** @description Position to continue the list from: the cursor of the next link of the previous page (opaque); only the limit and the selection parameters can change from a page to the next one */
                cursor?: components["parameters"]["Cursor"];
                /** @description Number of items of the page (0: all the items); by default, the page size of the server (100 unless configured otherwise) */
                limit?: components["parameters"]["Limit"];
                /** @description Sort fields, comma-separated, - for a descending order */
                sort?: ("id" | "-id" | "name" | "-name" | "description" | "-description" | "vrf" | "-vrf" | "virtualDevice" | "-virtualDevice" | "enabled" | "-enabled" | "level3" | "-level3")[];
                /** @description Free text search; fields: name, description */
                q?: string;
                /** @description true to count the matching items (in count; not counted by default) */
                count?: components["parameters"]["Count"];
                /** @description View of the items: brief (the declared schema), or full (all the properties of the object) */
                view?: components["parameters"]["ListView"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description Filter: id equal to */
                id?: number[];
                /** @description Filter: id not equal to */
                id__n?: number[];
                /** @description Filter: id lower than */
                id__lt?: number;
                /** @description Filter: id lower than or equal to */
                id__lte?: number;
                /** @description Filter: id greater than */
                id__gt?: number;
                /** @description Filter: id greater than or equal to */
                id__gte?: number;
                /** @description Filter: name equal to */
                name?: string[];
                /** @description Filter: name not equal to */
                name__n?: string[];
                /** @description Filter: name equal to, ignoring the case */
                name__ie?: string[];
                /** @description Filter: name not equal to, ignoring the case */
                name__nie?: string[];
                /** @description Filter: name contains, ignoring the case */
                name__ic?: string[];
                /** @description Filter: name doesn't contain, ignoring the case */
                name__nic?: string[];
                /** @description Filter: name starts with, ignoring the case */
                name__isw?: string[];
                /** @description Filter: name doesn't start with, ignoring the case */
                name__nisw?: string[];
                /** @description Filter: name ends with, ignoring the case */
                name__iew?: string[];
                /** @description Filter: name doesn't end with, ignoring the case */
                name__niew?: string[];
                /** @description Filter: name matches the (POSIX) regular expression */
                name__regex?: string[];
                /** @description Filter: name matches the (POSIX) regular expression, ignoring the case */
                name__iregex?: string[];
                /** @description Filter: name is empty (null, or an empty string) for true, isn't for false */
                name__empty?: boolean;
                /** @description Filter: description equal to */
                description?: string[];
                /** @description Filter: description not equal to */
                description__n?: string[];
                /** @description Filter: description equal to, ignoring the case */
                description__ie?: string[];
                /** @description Filter: description not equal to, ignoring the case */
                description__nie?: string[];
                /** @description Filter: description contains, ignoring the case */
                description__ic?: string[];
                /** @description Filter: description doesn't contain, ignoring the case */
                description__nic?: string[];
                /** @description Filter: description starts with, ignoring the case */
                description__isw?: string[];
                /** @description Filter: description doesn't start with, ignoring the case */
                description__nisw?: string[];
                /** @description Filter: description ends with, ignoring the case */
                description__iew?: string[];
                /** @description Filter: description doesn't end with, ignoring the case */
                description__niew?: string[];
                /** @description Filter: description matches the (POSIX) regular expression */
                description__regex?: string[];
                /** @description Filter: description matches the (POSIX) regular expression, ignoring the case */
                description__iregex?: string[];
                /** @description Filter: description is empty (null, or an empty string) for true, isn't for false */
                description__empty?: boolean;
                /** @description Filter: vrf equal to */
                vrf?: string[];
                /** @description Filter: vrf not equal to */
                vrf__n?: string[];
                /** @description Filter: vrf equal to, ignoring the case */
                vrf__ie?: string[];
                /** @description Filter: vrf not equal to, ignoring the case */
                vrf__nie?: string[];
                /** @description Filter: vrf contains, ignoring the case */
                vrf__ic?: string[];
                /** @description Filter: vrf doesn't contain, ignoring the case */
                vrf__nic?: string[];
                /** @description Filter: vrf starts with, ignoring the case */
                vrf__isw?: string[];
                /** @description Filter: vrf doesn't start with, ignoring the case */
                vrf__nisw?: string[];
                /** @description Filter: vrf ends with, ignoring the case */
                vrf__iew?: string[];
                /** @description Filter: vrf doesn't end with, ignoring the case */
                vrf__niew?: string[];
                /** @description Filter: vrf matches the (POSIX) regular expression */
                vrf__regex?: string[];
                /** @description Filter: vrf matches the (POSIX) regular expression, ignoring the case */
                vrf__iregex?: string[];
                /** @description Filter: vrf is empty (null, or an empty string) for true, isn't for false */
                vrf__empty?: boolean;
                /** @description Filter: virtualDevice equal to */
                virtualDevice?: string[];
                /** @description Filter: virtualDevice not equal to */
                virtualDevice__n?: string[];
                /** @description Filter: virtualDevice equal to, ignoring the case */
                virtualDevice__ie?: string[];
                /** @description Filter: virtualDevice not equal to, ignoring the case */
                virtualDevice__nie?: string[];
                /** @description Filter: virtualDevice contains, ignoring the case */
                virtualDevice__ic?: string[];
                /** @description Filter: virtualDevice doesn't contain, ignoring the case */
                virtualDevice__nic?: string[];
                /** @description Filter: virtualDevice starts with, ignoring the case */
                virtualDevice__isw?: string[];
                /** @description Filter: virtualDevice doesn't start with, ignoring the case */
                virtualDevice__nisw?: string[];
                /** @description Filter: virtualDevice ends with, ignoring the case */
                virtualDevice__iew?: string[];
                /** @description Filter: virtualDevice doesn't end with, ignoring the case */
                virtualDevice__niew?: string[];
                /** @description Filter: virtualDevice matches the (POSIX) regular expression */
                virtualDevice__regex?: string[];
                /** @description Filter: virtualDevice matches the (POSIX) regular expression, ignoring the case */
                virtualDevice__iregex?: string[];
                /** @description Filter: virtualDevice is empty (null, or an empty string) for true, isn't for false */
                virtualDevice__empty?: boolean;
                /** @description Filter: enabled equal to */
                enabled?: boolean[];
                /** @description Filter: level3 equal to */
                level3?: boolean[];
                /** @description Filter: macAddress equal to */
                macAddress?: string[];
                /** @description Filter: macAddress not equal to */
                macAddress__n?: string[];
                /** @description Filter: ipAddress equal to */
                ipAddress?: string[];
                /** @description Filter: ipAddress not equal to */
                ipAddress__n?: string[];
                /** @description Filter: ipAddress IP address within the given subnet (10.0.0.0/8) */
                ipAddress__net?: string[];
            };
            header?: never;
            path: {
                /** @description Device ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    Link: components["headers"]["Link"];
                    "X-Total-Count": components["headers"]["X-Total-Count"];
                    "Content-Disposition": components["headers"]["Content-Disposition"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ListResponseDeviceInterface"];
                    "application/xml": components["schemas"]["ListResponseDeviceInterface"];
                    "application/yaml": components["schemas"]["ListResponseDeviceInterface"];
                    "text/csv": string;
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": string;
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            404: components["responses"]["NotFound"];
        };
    };
    listDeviceModules: {
        parameters: {
            query?: {
                /** @description Whether to list the modules removed from the device too (false by default) */
                includeRemoved?: boolean;
                /** @description Position to continue the list from: the cursor of the next link of the previous page (opaque); only the limit and the selection parameters can change from a page to the next one */
                cursor?: components["parameters"]["Cursor"];
                /** @description Number of items of the page (0: all the items); by default, the page size of the server (100 unless configured otherwise) */
                limit?: components["parameters"]["Limit"];
                /** @description Sort fields, comma-separated, - for a descending order */
                sort?: ("id" | "-id" | "slot" | "-slot" | "partNumber" | "-partNumber" | "serialNumber" | "-serialNumber" | "firstSeenDate" | "-firstSeenDate" | "lastSeenDate" | "-lastSeenDate" | "removed" | "-removed")[];
                /** @description Free text search; fields: slot, partNumber, serialNumber */
                q?: string;
                /** @description true to count the matching items (in count; not counted by default) */
                count?: components["parameters"]["Count"];
                /** @description View of the items: brief (the declared schema), or full (all the properties of the object) */
                view?: components["parameters"]["ListView"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description Filter: id equal to */
                id?: number[];
                /** @description Filter: id not equal to */
                id__n?: number[];
                /** @description Filter: id lower than */
                id__lt?: number;
                /** @description Filter: id lower than or equal to */
                id__lte?: number;
                /** @description Filter: id greater than */
                id__gt?: number;
                /** @description Filter: id greater than or equal to */
                id__gte?: number;
                /** @description Filter: slot equal to */
                slot?: string[];
                /** @description Filter: slot not equal to */
                slot__n?: string[];
                /** @description Filter: slot equal to, ignoring the case */
                slot__ie?: string[];
                /** @description Filter: slot not equal to, ignoring the case */
                slot__nie?: string[];
                /** @description Filter: slot contains, ignoring the case */
                slot__ic?: string[];
                /** @description Filter: slot doesn't contain, ignoring the case */
                slot__nic?: string[];
                /** @description Filter: slot starts with, ignoring the case */
                slot__isw?: string[];
                /** @description Filter: slot doesn't start with, ignoring the case */
                slot__nisw?: string[];
                /** @description Filter: slot ends with, ignoring the case */
                slot__iew?: string[];
                /** @description Filter: slot doesn't end with, ignoring the case */
                slot__niew?: string[];
                /** @description Filter: slot matches the (POSIX) regular expression */
                slot__regex?: string[];
                /** @description Filter: slot matches the (POSIX) regular expression, ignoring the case */
                slot__iregex?: string[];
                /** @description Filter: slot is empty (null, or an empty string) for true, isn't for false */
                slot__empty?: boolean;
                /** @description Filter: partNumber equal to */
                partNumber?: string[];
                /** @description Filter: partNumber not equal to */
                partNumber__n?: string[];
                /** @description Filter: partNumber equal to, ignoring the case */
                partNumber__ie?: string[];
                /** @description Filter: partNumber not equal to, ignoring the case */
                partNumber__nie?: string[];
                /** @description Filter: partNumber contains, ignoring the case */
                partNumber__ic?: string[];
                /** @description Filter: partNumber doesn't contain, ignoring the case */
                partNumber__nic?: string[];
                /** @description Filter: partNumber starts with, ignoring the case */
                partNumber__isw?: string[];
                /** @description Filter: partNumber doesn't start with, ignoring the case */
                partNumber__nisw?: string[];
                /** @description Filter: partNumber ends with, ignoring the case */
                partNumber__iew?: string[];
                /** @description Filter: partNumber doesn't end with, ignoring the case */
                partNumber__niew?: string[];
                /** @description Filter: partNumber matches the (POSIX) regular expression */
                partNumber__regex?: string[];
                /** @description Filter: partNumber matches the (POSIX) regular expression, ignoring the case */
                partNumber__iregex?: string[];
                /** @description Filter: partNumber is empty (null, or an empty string) for true, isn't for false */
                partNumber__empty?: boolean;
                /** @description Filter: serialNumber equal to */
                serialNumber?: string[];
                /** @description Filter: serialNumber not equal to */
                serialNumber__n?: string[];
                /** @description Filter: serialNumber equal to, ignoring the case */
                serialNumber__ie?: string[];
                /** @description Filter: serialNumber not equal to, ignoring the case */
                serialNumber__nie?: string[];
                /** @description Filter: serialNumber contains, ignoring the case */
                serialNumber__ic?: string[];
                /** @description Filter: serialNumber doesn't contain, ignoring the case */
                serialNumber__nic?: string[];
                /** @description Filter: serialNumber starts with, ignoring the case */
                serialNumber__isw?: string[];
                /** @description Filter: serialNumber doesn't start with, ignoring the case */
                serialNumber__nisw?: string[];
                /** @description Filter: serialNumber ends with, ignoring the case */
                serialNumber__iew?: string[];
                /** @description Filter: serialNumber doesn't end with, ignoring the case */
                serialNumber__niew?: string[];
                /** @description Filter: serialNumber matches the (POSIX) regular expression */
                serialNumber__regex?: string[];
                /** @description Filter: serialNumber matches the (POSIX) regular expression, ignoring the case */
                serialNumber__iregex?: string[];
                /** @description Filter: serialNumber is empty (null, or an empty string) for true, isn't for false */
                serialNumber__empty?: boolean;
                /** @description Filter: firstSeenDate equal to */
                firstSeenDate?: string[];
                /** @description Filter: firstSeenDate not equal to */
                firstSeenDate__n?: string[];
                /** @description Filter: firstSeenDate lower than */
                firstSeenDate__lt?: string;
                /** @description Filter: firstSeenDate lower than or equal to */
                firstSeenDate__lte?: string;
                /** @description Filter: firstSeenDate greater than */
                firstSeenDate__gt?: string;
                /** @description Filter: firstSeenDate greater than or equal to */
                firstSeenDate__gte?: string;
                /** @description Filter: firstSeenDate is empty (null, or an empty string) for true, isn't for false */
                firstSeenDate__empty?: boolean;
                /** @description Filter: lastSeenDate equal to */
                lastSeenDate?: string[];
                /** @description Filter: lastSeenDate not equal to */
                lastSeenDate__n?: string[];
                /** @description Filter: lastSeenDate lower than */
                lastSeenDate__lt?: string;
                /** @description Filter: lastSeenDate lower than or equal to */
                lastSeenDate__lte?: string;
                /** @description Filter: lastSeenDate greater than */
                lastSeenDate__gt?: string;
                /** @description Filter: lastSeenDate greater than or equal to */
                lastSeenDate__gte?: string;
                /** @description Filter: lastSeenDate is empty (null, or an empty string) for true, isn't for false */
                lastSeenDate__empty?: boolean;
                /** @description Filter: removed equal to */
                removed?: boolean[];
            };
            header?: never;
            path: {
                /** @description Device ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    Link: components["headers"]["Link"];
                    "X-Total-Count": components["headers"]["X-Total-Count"];
                    "Content-Disposition": components["headers"]["Content-Disposition"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ListResponseDeviceModule"];
                    "application/xml": components["schemas"]["ListResponseDeviceModule"];
                    "application/yaml": components["schemas"]["ListResponseDeviceModule"];
                    "text/csv": string;
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": string;
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            404: components["responses"]["NotFound"];
        };
    };
    checkCompliance: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["TaskExpand"][];
            };
            header?: never;
            path: {
                /** @description Device ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: {
            content: {
                "application/json": components["schemas"]["ComplianceCheckRequest"];
                "application/xml": components["schemas"]["ComplianceCheckRequest"];
                "application/yaml": components["schemas"]["ComplianceCheckRequest"];
            };
        };
        responses: {
            /** @description Accepted (Location: the task doing the work) */
            202: {
                headers: {
                    Location: components["headers"]["Location"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Task"];
                    "application/xml": components["schemas"]["Task"];
                    "application/yaml": components["schemas"]["Task"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
        };
    };
    listDevices: {
        parameters: {
            query?: {
                /** @description Device search query, in the Netshot query language */
                query?: string;
                /** @description Excel export only: the extra sheets of the workbook, comma-separated (inventoryHistory: with the removed modules) */
                include?: ("interfaces" | "inventory" | "inventoryHistory" | "compliance" | "groups" | "driverAttributes")[];
                /** @description Position to continue the list from: the cursor of the next link of the previous page (opaque); only the limit and the selection parameters can change from a page to the next one */
                cursor?: components["parameters"]["Cursor"];
                /** @description Number of items of the page (0: all the items); by default, the page size of the server (100 unless configured otherwise) */
                limit?: components["parameters"]["Limit"];
                /** @description Sort fields, comma-separated, - for a descending order */
                sort?: ("id" | "-id" | "name" | "-name" | "mgmtAddress" | "-mgmtAddress" | "status" | "-status" | "family" | "-family" | "driver" | "-driver" | "networkClass" | "-networkClass" | "softwareVersion" | "-softwareVersion" | "softwareLevel" | "-softwareLevel" | "serialNumber" | "-serialNumber" | "location" | "-location" | "contact" | "-contact" | "creator" | "-creator" | "creationDate" | "-creationDate" | "changeDate" | "-changeDate" | "eolDate" | "-eolDate" | "eosDate" | "-eosDate" | "lastSnapshotSuccessDate" | "-lastSnapshotSuccessDate" | "lastSnapshotFailureDate" | "-lastSnapshotFailureDate")[];
                /** @description Free text search; fields: name, mgmtAddress, family, softwareVersion, serialNumber, location, contact, comments */
                q?: string;
                /** @description true to count the matching items (in count; not counted by default) */
                count?: components["parameters"]["Count"];
                /** @description View of the items: brief (the declared schema), or full (all the properties of the object) */
                view?: components["parameters"]["ListView"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["DeviceExpand"][];
                /** @description Filter: id equal to */
                id?: number[];
                /** @description Filter: id not equal to */
                id__n?: number[];
                /** @description Filter: id lower than */
                id__lt?: number;
                /** @description Filter: id lower than or equal to */
                id__lte?: number;
                /** @description Filter: id greater than */
                id__gt?: number;
                /** @description Filter: id greater than or equal to */
                id__gte?: number;
                /** @description Filter: name equal to */
                name?: string[];
                /** @description Filter: name not equal to */
                name__n?: string[];
                /** @description Filter: name equal to, ignoring the case */
                name__ie?: string[];
                /** @description Filter: name not equal to, ignoring the case */
                name__nie?: string[];
                /** @description Filter: name contains, ignoring the case */
                name__ic?: string[];
                /** @description Filter: name doesn't contain, ignoring the case */
                name__nic?: string[];
                /** @description Filter: name starts with, ignoring the case */
                name__isw?: string[];
                /** @description Filter: name doesn't start with, ignoring the case */
                name__nisw?: string[];
                /** @description Filter: name ends with, ignoring the case */
                name__iew?: string[];
                /** @description Filter: name doesn't end with, ignoring the case */
                name__niew?: string[];
                /** @description Filter: name matches the (POSIX) regular expression */
                name__regex?: string[];
                /** @description Filter: name matches the (POSIX) regular expression, ignoring the case */
                name__iregex?: string[];
                /** @description Filter: name is empty (null, or an empty string) for true, isn't for false */
                name__empty?: boolean;
                /** @description Filter: mgmtAddress equal to */
                mgmtAddress?: string[];
                /** @description Filter: mgmtAddress not equal to */
                mgmtAddress__n?: string[];
                /** @description Filter: mgmtAddress equal to, ignoring the case */
                mgmtAddress__ie?: string[];
                /** @description Filter: mgmtAddress not equal to, ignoring the case */
                mgmtAddress__nie?: string[];
                /** @description Filter: mgmtAddress contains, ignoring the case */
                mgmtAddress__ic?: string[];
                /** @description Filter: mgmtAddress doesn't contain, ignoring the case */
                mgmtAddress__nic?: string[];
                /** @description Filter: mgmtAddress starts with, ignoring the case */
                mgmtAddress__isw?: string[];
                /** @description Filter: mgmtAddress doesn't start with, ignoring the case */
                mgmtAddress__nisw?: string[];
                /** @description Filter: mgmtAddress ends with, ignoring the case */
                mgmtAddress__iew?: string[];
                /** @description Filter: mgmtAddress doesn't end with, ignoring the case */
                mgmtAddress__niew?: string[];
                /** @description Filter: mgmtAddress matches the (POSIX) regular expression */
                mgmtAddress__regex?: string[];
                /** @description Filter: mgmtAddress matches the (POSIX) regular expression, ignoring the case */
                mgmtAddress__iregex?: string[];
                /** @description Filter: mgmtAddress is empty (null, or an empty string) for true, isn't for false */
                mgmtAddress__empty?: boolean;
                /** @description Filter: status equal to */
                status?: ("DISABLED" | "INPRODUCTION" | "PREPRODUCTION")[];
                /** @description Filter: status not equal to */
                status__n?: ("DISABLED" | "INPRODUCTION" | "PREPRODUCTION")[];
                /** @description Filter: status is empty (null, or an empty string) for true, isn't for false */
                status__empty?: boolean;
                /** @description Filter: mgmtDomain equal to */
                mgmtDomain?: number[];
                /** @description Filter: mgmtDomain not equal to */
                mgmtDomain__n?: number[];
                /** @description Filter: mgmtDomain is empty (null, or an empty string) for true, isn't for false */
                mgmtDomain__empty?: boolean;
                /** @description Filter: family equal to */
                family?: string[];
                /** @description Filter: family not equal to */
                family__n?: string[];
                /** @description Filter: family equal to, ignoring the case */
                family__ie?: string[];
                /** @description Filter: family not equal to, ignoring the case */
                family__nie?: string[];
                /** @description Filter: family contains, ignoring the case */
                family__ic?: string[];
                /** @description Filter: family doesn't contain, ignoring the case */
                family__nic?: string[];
                /** @description Filter: family starts with, ignoring the case */
                family__isw?: string[];
                /** @description Filter: family doesn't start with, ignoring the case */
                family__nisw?: string[];
                /** @description Filter: family ends with, ignoring the case */
                family__iew?: string[];
                /** @description Filter: family doesn't end with, ignoring the case */
                family__niew?: string[];
                /** @description Filter: family matches the (POSIX) regular expression */
                family__regex?: string[];
                /** @description Filter: family matches the (POSIX) regular expression, ignoring the case */
                family__iregex?: string[];
                /** @description Filter: family is empty (null, or an empty string) for true, isn't for false */
                family__empty?: boolean;
                /** @description Filter: driver equal to */
                driver?: string[];
                /** @description Filter: driver not equal to */
                driver__n?: string[];
                /** @description Filter: driver equal to, ignoring the case */
                driver__ie?: string[];
                /** @description Filter: driver not equal to, ignoring the case */
                driver__nie?: string[];
                /** @description Filter: driver contains, ignoring the case */
                driver__ic?: string[];
                /** @description Filter: driver doesn't contain, ignoring the case */
                driver__nic?: string[];
                /** @description Filter: driver starts with, ignoring the case */
                driver__isw?: string[];
                /** @description Filter: driver doesn't start with, ignoring the case */
                driver__nisw?: string[];
                /** @description Filter: driver ends with, ignoring the case */
                driver__iew?: string[];
                /** @description Filter: driver doesn't end with, ignoring the case */
                driver__niew?: string[];
                /** @description Filter: driver matches the (POSIX) regular expression */
                driver__regex?: string[];
                /** @description Filter: driver matches the (POSIX) regular expression, ignoring the case */
                driver__iregex?: string[];
                /** @description Filter: driver is empty (null, or an empty string) for true, isn't for false */
                driver__empty?: boolean;
                /** @description Filter: networkClass equal to */
                networkClass?: ("FIREWALL" | "LOADBALANCER" | "ROUTER" | "SERVER" | "SWITCH" | "SWITCHROUTER" | "ACCESSPOINT" | "WIRELESSCONTROLLER" | "CONSOLESERVER" | "UNKNOWN" | "VOICEGATEWAY")[];
                /** @description Filter: networkClass not equal to */
                networkClass__n?: ("FIREWALL" | "LOADBALANCER" | "ROUTER" | "SERVER" | "SWITCH" | "SWITCHROUTER" | "ACCESSPOINT" | "WIRELESSCONTROLLER" | "CONSOLESERVER" | "UNKNOWN" | "VOICEGATEWAY")[];
                /** @description Filter: networkClass is empty (null, or an empty string) for true, isn't for false */
                networkClass__empty?: boolean;
                /** @description Filter: softwareVersion equal to */
                softwareVersion?: string[];
                /** @description Filter: softwareVersion not equal to */
                softwareVersion__n?: string[];
                /** @description Filter: softwareVersion equal to, ignoring the case */
                softwareVersion__ie?: string[];
                /** @description Filter: softwareVersion not equal to, ignoring the case */
                softwareVersion__nie?: string[];
                /** @description Filter: softwareVersion contains, ignoring the case */
                softwareVersion__ic?: string[];
                /** @description Filter: softwareVersion doesn't contain, ignoring the case */
                softwareVersion__nic?: string[];
                /** @description Filter: softwareVersion starts with, ignoring the case */
                softwareVersion__isw?: string[];
                /** @description Filter: softwareVersion doesn't start with, ignoring the case */
                softwareVersion__nisw?: string[];
                /** @description Filter: softwareVersion ends with, ignoring the case */
                softwareVersion__iew?: string[];
                /** @description Filter: softwareVersion doesn't end with, ignoring the case */
                softwareVersion__niew?: string[];
                /** @description Filter: softwareVersion matches the (POSIX) regular expression */
                softwareVersion__regex?: string[];
                /** @description Filter: softwareVersion matches the (POSIX) regular expression, ignoring the case */
                softwareVersion__iregex?: string[];
                /** @description Filter: softwareVersion is empty (null, or an empty string) for true, isn't for false */
                softwareVersion__empty?: boolean;
                /** @description Filter: softwareLevel equal to */
                softwareLevel?: ("GOLD" | "SILVER" | "BRONZE" | "UNKNOWN")[];
                /** @description Filter: softwareLevel not equal to */
                softwareLevel__n?: ("GOLD" | "SILVER" | "BRONZE" | "UNKNOWN")[];
                /** @description Filter: softwareLevel is empty (null, or an empty string) for true, isn't for false */
                softwareLevel__empty?: boolean;
                /** @description Filter: serialNumber equal to */
                serialNumber?: string[];
                /** @description Filter: serialNumber not equal to */
                serialNumber__n?: string[];
                /** @description Filter: serialNumber equal to, ignoring the case */
                serialNumber__ie?: string[];
                /** @description Filter: serialNumber not equal to, ignoring the case */
                serialNumber__nie?: string[];
                /** @description Filter: serialNumber contains, ignoring the case */
                serialNumber__ic?: string[];
                /** @description Filter: serialNumber doesn't contain, ignoring the case */
                serialNumber__nic?: string[];
                /** @description Filter: serialNumber starts with, ignoring the case */
                serialNumber__isw?: string[];
                /** @description Filter: serialNumber doesn't start with, ignoring the case */
                serialNumber__nisw?: string[];
                /** @description Filter: serialNumber ends with, ignoring the case */
                serialNumber__iew?: string[];
                /** @description Filter: serialNumber doesn't end with, ignoring the case */
                serialNumber__niew?: string[];
                /** @description Filter: serialNumber matches the (POSIX) regular expression */
                serialNumber__regex?: string[];
                /** @description Filter: serialNumber matches the (POSIX) regular expression, ignoring the case */
                serialNumber__iregex?: string[];
                /** @description Filter: serialNumber is empty (null, or an empty string) for true, isn't for false */
                serialNumber__empty?: boolean;
                /** @description Filter: location equal to */
                location?: string[];
                /** @description Filter: location not equal to */
                location__n?: string[];
                /** @description Filter: location equal to, ignoring the case */
                location__ie?: string[];
                /** @description Filter: location not equal to, ignoring the case */
                location__nie?: string[];
                /** @description Filter: location contains, ignoring the case */
                location__ic?: string[];
                /** @description Filter: location doesn't contain, ignoring the case */
                location__nic?: string[];
                /** @description Filter: location starts with, ignoring the case */
                location__isw?: string[];
                /** @description Filter: location doesn't start with, ignoring the case */
                location__nisw?: string[];
                /** @description Filter: location ends with, ignoring the case */
                location__iew?: string[];
                /** @description Filter: location doesn't end with, ignoring the case */
                location__niew?: string[];
                /** @description Filter: location matches the (POSIX) regular expression */
                location__regex?: string[];
                /** @description Filter: location matches the (POSIX) regular expression, ignoring the case */
                location__iregex?: string[];
                /** @description Filter: location is empty (null, or an empty string) for true, isn't for false */
                location__empty?: boolean;
                /** @description Filter: contact equal to */
                contact?: string[];
                /** @description Filter: contact not equal to */
                contact__n?: string[];
                /** @description Filter: contact equal to, ignoring the case */
                contact__ie?: string[];
                /** @description Filter: contact not equal to, ignoring the case */
                contact__nie?: string[];
                /** @description Filter: contact contains, ignoring the case */
                contact__ic?: string[];
                /** @description Filter: contact doesn't contain, ignoring the case */
                contact__nic?: string[];
                /** @description Filter: contact starts with, ignoring the case */
                contact__isw?: string[];
                /** @description Filter: contact doesn't start with, ignoring the case */
                contact__nisw?: string[];
                /** @description Filter: contact ends with, ignoring the case */
                contact__iew?: string[];
                /** @description Filter: contact doesn't end with, ignoring the case */
                contact__niew?: string[];
                /** @description Filter: contact matches the (POSIX) regular expression */
                contact__regex?: string[];
                /** @description Filter: contact matches the (POSIX) regular expression, ignoring the case */
                contact__iregex?: string[];
                /** @description Filter: contact is empty (null, or an empty string) for true, isn't for false */
                contact__empty?: boolean;
                /** @description Filter: comments equal to */
                comments?: string[];
                /** @description Filter: comments not equal to */
                comments__n?: string[];
                /** @description Filter: comments equal to, ignoring the case */
                comments__ie?: string[];
                /** @description Filter: comments not equal to, ignoring the case */
                comments__nie?: string[];
                /** @description Filter: comments contains, ignoring the case */
                comments__ic?: string[];
                /** @description Filter: comments doesn't contain, ignoring the case */
                comments__nic?: string[];
                /** @description Filter: comments starts with, ignoring the case */
                comments__isw?: string[];
                /** @description Filter: comments doesn't start with, ignoring the case */
                comments__nisw?: string[];
                /** @description Filter: comments ends with, ignoring the case */
                comments__iew?: string[];
                /** @description Filter: comments doesn't end with, ignoring the case */
                comments__niew?: string[];
                /** @description Filter: comments matches the (POSIX) regular expression */
                comments__regex?: string[];
                /** @description Filter: comments matches the (POSIX) regular expression, ignoring the case */
                comments__iregex?: string[];
                /** @description Filter: comments is empty (null, or an empty string) for true, isn't for false */
                comments__empty?: boolean;
                /** @description Filter: creator equal to */
                creator?: string[];
                /** @description Filter: creator not equal to */
                creator__n?: string[];
                /** @description Filter: creator equal to, ignoring the case */
                creator__ie?: string[];
                /** @description Filter: creator not equal to, ignoring the case */
                creator__nie?: string[];
                /** @description Filter: creator contains, ignoring the case */
                creator__ic?: string[];
                /** @description Filter: creator doesn't contain, ignoring the case */
                creator__nic?: string[];
                /** @description Filter: creator starts with, ignoring the case */
                creator__isw?: string[];
                /** @description Filter: creator doesn't start with, ignoring the case */
                creator__nisw?: string[];
                /** @description Filter: creator ends with, ignoring the case */
                creator__iew?: string[];
                /** @description Filter: creator doesn't end with, ignoring the case */
                creator__niew?: string[];
                /** @description Filter: creator matches the (POSIX) regular expression */
                creator__regex?: string[];
                /** @description Filter: creator matches the (POSIX) regular expression, ignoring the case */
                creator__iregex?: string[];
                /** @description Filter: creator is empty (null, or an empty string) for true, isn't for false */
                creator__empty?: boolean;
                /** @description Filter: cachedIpAddress equal to */
                cachedIpAddress?: string[];
                /** @description Filter: cachedIpAddress not equal to */
                cachedIpAddress__n?: string[];
                /** @description Filter: cachedIpAddress is empty (null, or an empty string) for true, isn't for false */
                cachedIpAddress__empty?: boolean;
                /** @description Filter: cachedIpAddress IP address within the given subnet (10.0.0.0/8) */
                cachedIpAddress__net?: string[];
                /** @description Filter: creationDate equal to */
                creationDate?: string[];
                /** @description Filter: creationDate not equal to */
                creationDate__n?: string[];
                /** @description Filter: creationDate lower than */
                creationDate__lt?: string;
                /** @description Filter: creationDate lower than or equal to */
                creationDate__lte?: string;
                /** @description Filter: creationDate greater than */
                creationDate__gt?: string;
                /** @description Filter: creationDate greater than or equal to */
                creationDate__gte?: string;
                /** @description Filter: creationDate is empty (null, or an empty string) for true, isn't for false */
                creationDate__empty?: boolean;
                /** @description Filter: changeDate equal to */
                changeDate?: string[];
                /** @description Filter: changeDate not equal to */
                changeDate__n?: string[];
                /** @description Filter: changeDate lower than */
                changeDate__lt?: string;
                /** @description Filter: changeDate lower than or equal to */
                changeDate__lte?: string;
                /** @description Filter: changeDate greater than */
                changeDate__gt?: string;
                /** @description Filter: changeDate greater than or equal to */
                changeDate__gte?: string;
                /** @description Filter: changeDate is empty (null, or an empty string) for true, isn't for false */
                changeDate__empty?: boolean;
                /** @description Filter: eolDate equal to */
                eolDate?: string[];
                /** @description Filter: eolDate not equal to */
                eolDate__n?: string[];
                /** @description Filter: eolDate lower than */
                eolDate__lt?: string;
                /** @description Filter: eolDate lower than or equal to */
                eolDate__lte?: string;
                /** @description Filter: eolDate greater than */
                eolDate__gt?: string;
                /** @description Filter: eolDate greater than or equal to */
                eolDate__gte?: string;
                /** @description Filter: eolDate is empty (null, or an empty string) for true, isn't for false */
                eolDate__empty?: boolean;
                /** @description Filter: eosDate equal to */
                eosDate?: string[];
                /** @description Filter: eosDate not equal to */
                eosDate__n?: string[];
                /** @description Filter: eosDate lower than */
                eosDate__lt?: string;
                /** @description Filter: eosDate lower than or equal to */
                eosDate__lte?: string;
                /** @description Filter: eosDate greater than */
                eosDate__gt?: string;
                /** @description Filter: eosDate greater than or equal to */
                eosDate__gte?: string;
                /** @description Filter: eosDate is empty (null, or an empty string) for true, isn't for false */
                eosDate__empty?: boolean;
                /** @description Filter: lastSnapshotSuccessDate equal to */
                lastSnapshotSuccessDate?: string[];
                /** @description Filter: lastSnapshotSuccessDate not equal to */
                lastSnapshotSuccessDate__n?: string[];
                /** @description Filter: lastSnapshotSuccessDate lower than */
                lastSnapshotSuccessDate__lt?: string;
                /** @description Filter: lastSnapshotSuccessDate lower than or equal to */
                lastSnapshotSuccessDate__lte?: string;
                /** @description Filter: lastSnapshotSuccessDate greater than */
                lastSnapshotSuccessDate__gt?: string;
                /** @description Filter: lastSnapshotSuccessDate greater than or equal to */
                lastSnapshotSuccessDate__gte?: string;
                /** @description Filter: lastSnapshotSuccessDate is empty (null, or an empty string) for true, isn't for false */
                lastSnapshotSuccessDate__empty?: boolean;
                /** @description Filter: lastSnapshotFailureDate equal to */
                lastSnapshotFailureDate?: string[];
                /** @description Filter: lastSnapshotFailureDate not equal to */
                lastSnapshotFailureDate__n?: string[];
                /** @description Filter: lastSnapshotFailureDate lower than */
                lastSnapshotFailureDate__lt?: string;
                /** @description Filter: lastSnapshotFailureDate lower than or equal to */
                lastSnapshotFailureDate__lte?: string;
                /** @description Filter: lastSnapshotFailureDate greater than */
                lastSnapshotFailureDate__gt?: string;
                /** @description Filter: lastSnapshotFailureDate greater than or equal to */
                lastSnapshotFailureDate__gte?: string;
                /** @description Filter: lastSnapshotFailureDate is empty (null, or an empty string) for true, isn't for false */
                lastSnapshotFailureDate__empty?: boolean;
                /** @description Filter: group equal to */
                group?: number[];
                /** @description Filter: group not equal to */
                group__n?: number[];
                /** @description Filter: tag equal to */
                tag?: string[];
                /** @description Filter: tag not equal to */
                tag__n?: string[];
                /** @description Filter: tag equal to, ignoring the case */
                tag__ie?: string[];
                /** @description Filter: tag not equal to, ignoring the case */
                tag__nie?: string[];
                /** @description Filter: tag contains, ignoring the case */
                tag__ic?: string[];
                /** @description Filter: tag doesn't contain, ignoring the case */
                tag__nic?: string[];
                /** @description Filter: tag starts with, ignoring the case */
                tag__isw?: string[];
                /** @description Filter: tag doesn't start with, ignoring the case */
                tag__nisw?: string[];
                /** @description Filter: tag is empty (null, or an empty string) for true, isn't for false */
                tag__empty?: boolean;
                /** @description Filter: compliant equal to */
                compliant?: boolean[];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    Link: components["headers"]["Link"];
                    "X-Total-Count": components["headers"]["X-Total-Count"];
                    "Content-Disposition": components["headers"]["Content-Disposition"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ListResponseDevice"];
                    "application/xml": components["schemas"]["ListResponseDevice"];
                    "application/yaml": components["schemas"]["ListResponseDevice"];
                    "text/csv": string;
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": string;
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
        };
    };
    createDevice: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["TaskExpand"][];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["DeviceCreationRequest"];
                "application/xml": components["schemas"]["DeviceCreationRequest"];
                "application/yaml": components["schemas"]["DeviceCreationRequest"];
            };
        };
        responses: {
            /** @description Accepted (Location: the task doing the work) */
            202: {
                headers: {
                    Location: components["headers"]["Location"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Task"];
                    "application/xml": components["schemas"]["Task"];
                    "application/yaml": components["schemas"]["Task"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            409: components["responses"]["Conflict"];
        };
    };
    getDevice: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["DeviceExpand"][];
            };
            header?: never;
            path: {
                /** @description Device ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Device"];
                    "application/xml": components["schemas"]["Device"];
                    "application/yaml": components["schemas"]["Device"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            404: components["responses"]["NotFound"];
        };
    };
    replaceDevice: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["DeviceExpand"][];
            };
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description Device ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["DeviceRequest"];
                "application/xml": components["schemas"]["DeviceRequest"];
                "application/yaml": components["schemas"]["DeviceRequest"];
            };
        };
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Device"];
                    "application/xml": components["schemas"]["Device"];
                    "application/yaml": components["schemas"]["Device"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    deleteDevice: {
        parameters: {
            query?: never;
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description Device ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description No content */
            204: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    updateDevice: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["DeviceExpand"][];
            };
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description Device ID */
                id: number;
            };
            cookie?: never;
        };
        /** @description The properties to change */
        requestBody: {
            content: {
                "application/merge-patch+json": components["schemas"]["DevicePatch"];
                "application/json": components["schemas"]["DevicePatch"];
                "application/xml": components["schemas"]["DevicePatch"];
                "application/yaml": components["schemas"]["DevicePatch"];
            };
        };
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Device"];
                    "application/xml": components["schemas"]["Device"];
                    "application/yaml": components["schemas"]["Device"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    getDeviceStats: {
        parameters: {
            query?: {
                /** @description Device search query, in the Netshot query language */
                query?: string;
                /** @description Free text search (as in the list) */
                q?: string;
                /** @description Fields to count by (up to two), comma-separated */
                groupBy?: ("status" | "mgmtDomain" | "family" | "driver" | "networkClass" | "softwareVersion" | "softwareLevel" | "location" | "eolDate" | "eosDate" | "group" | "tag" | "compliant")[];
                /** @description Size of the time buckets */
                interval?: components["parameters"]["StatsInterval"];
                /** @description Date field of the time buckets */
                on?: "creationDate" | "changeDate" | "eolDate" | "eosDate" | "lastSnapshotSuccessDate" | "lastSnapshotFailureDate";
                /** @description Start of the range (included) */
                from?: components["parameters"]["StatsFrom"];
                /** @description End of the range (excluded) */
                to?: components["parameters"]["StatsTo"];
                /** @description Time zone of the buckets (IANA name, UTC by default) */
                timeZone?: components["parameters"]["StatsTimeZone"];
                /** @description Filter: id equal to */
                id?: number[];
                /** @description Filter: id not equal to */
                id__n?: number[];
                /** @description Filter: id lower than */
                id__lt?: number;
                /** @description Filter: id lower than or equal to */
                id__lte?: number;
                /** @description Filter: id greater than */
                id__gt?: number;
                /** @description Filter: id greater than or equal to */
                id__gte?: number;
                /** @description Filter: name equal to */
                name?: string[];
                /** @description Filter: name not equal to */
                name__n?: string[];
                /** @description Filter: name equal to, ignoring the case */
                name__ie?: string[];
                /** @description Filter: name not equal to, ignoring the case */
                name__nie?: string[];
                /** @description Filter: name contains, ignoring the case */
                name__ic?: string[];
                /** @description Filter: name doesn't contain, ignoring the case */
                name__nic?: string[];
                /** @description Filter: name starts with, ignoring the case */
                name__isw?: string[];
                /** @description Filter: name doesn't start with, ignoring the case */
                name__nisw?: string[];
                /** @description Filter: name ends with, ignoring the case */
                name__iew?: string[];
                /** @description Filter: name doesn't end with, ignoring the case */
                name__niew?: string[];
                /** @description Filter: name matches the (POSIX) regular expression */
                name__regex?: string[];
                /** @description Filter: name matches the (POSIX) regular expression, ignoring the case */
                name__iregex?: string[];
                /** @description Filter: name is empty (null, or an empty string) for true, isn't for false */
                name__empty?: boolean;
                /** @description Filter: mgmtAddress equal to */
                mgmtAddress?: string[];
                /** @description Filter: mgmtAddress not equal to */
                mgmtAddress__n?: string[];
                /** @description Filter: mgmtAddress equal to, ignoring the case */
                mgmtAddress__ie?: string[];
                /** @description Filter: mgmtAddress not equal to, ignoring the case */
                mgmtAddress__nie?: string[];
                /** @description Filter: mgmtAddress contains, ignoring the case */
                mgmtAddress__ic?: string[];
                /** @description Filter: mgmtAddress doesn't contain, ignoring the case */
                mgmtAddress__nic?: string[];
                /** @description Filter: mgmtAddress starts with, ignoring the case */
                mgmtAddress__isw?: string[];
                /** @description Filter: mgmtAddress doesn't start with, ignoring the case */
                mgmtAddress__nisw?: string[];
                /** @description Filter: mgmtAddress ends with, ignoring the case */
                mgmtAddress__iew?: string[];
                /** @description Filter: mgmtAddress doesn't end with, ignoring the case */
                mgmtAddress__niew?: string[];
                /** @description Filter: mgmtAddress matches the (POSIX) regular expression */
                mgmtAddress__regex?: string[];
                /** @description Filter: mgmtAddress matches the (POSIX) regular expression, ignoring the case */
                mgmtAddress__iregex?: string[];
                /** @description Filter: mgmtAddress is empty (null, or an empty string) for true, isn't for false */
                mgmtAddress__empty?: boolean;
                /** @description Filter: status equal to */
                status?: ("DISABLED" | "INPRODUCTION" | "PREPRODUCTION")[];
                /** @description Filter: status not equal to */
                status__n?: ("DISABLED" | "INPRODUCTION" | "PREPRODUCTION")[];
                /** @description Filter: status is empty (null, or an empty string) for true, isn't for false */
                status__empty?: boolean;
                /** @description Filter: mgmtDomain equal to */
                mgmtDomain?: number[];
                /** @description Filter: mgmtDomain not equal to */
                mgmtDomain__n?: number[];
                /** @description Filter: mgmtDomain is empty (null, or an empty string) for true, isn't for false */
                mgmtDomain__empty?: boolean;
                /** @description Filter: family equal to */
                family?: string[];
                /** @description Filter: family not equal to */
                family__n?: string[];
                /** @description Filter: family equal to, ignoring the case */
                family__ie?: string[];
                /** @description Filter: family not equal to, ignoring the case */
                family__nie?: string[];
                /** @description Filter: family contains, ignoring the case */
                family__ic?: string[];
                /** @description Filter: family doesn't contain, ignoring the case */
                family__nic?: string[];
                /** @description Filter: family starts with, ignoring the case */
                family__isw?: string[];
                /** @description Filter: family doesn't start with, ignoring the case */
                family__nisw?: string[];
                /** @description Filter: family ends with, ignoring the case */
                family__iew?: string[];
                /** @description Filter: family doesn't end with, ignoring the case */
                family__niew?: string[];
                /** @description Filter: family matches the (POSIX) regular expression */
                family__regex?: string[];
                /** @description Filter: family matches the (POSIX) regular expression, ignoring the case */
                family__iregex?: string[];
                /** @description Filter: family is empty (null, or an empty string) for true, isn't for false */
                family__empty?: boolean;
                /** @description Filter: driver equal to */
                driver?: string[];
                /** @description Filter: driver not equal to */
                driver__n?: string[];
                /** @description Filter: driver equal to, ignoring the case */
                driver__ie?: string[];
                /** @description Filter: driver not equal to, ignoring the case */
                driver__nie?: string[];
                /** @description Filter: driver contains, ignoring the case */
                driver__ic?: string[];
                /** @description Filter: driver doesn't contain, ignoring the case */
                driver__nic?: string[];
                /** @description Filter: driver starts with, ignoring the case */
                driver__isw?: string[];
                /** @description Filter: driver doesn't start with, ignoring the case */
                driver__nisw?: string[];
                /** @description Filter: driver ends with, ignoring the case */
                driver__iew?: string[];
                /** @description Filter: driver doesn't end with, ignoring the case */
                driver__niew?: string[];
                /** @description Filter: driver matches the (POSIX) regular expression */
                driver__regex?: string[];
                /** @description Filter: driver matches the (POSIX) regular expression, ignoring the case */
                driver__iregex?: string[];
                /** @description Filter: driver is empty (null, or an empty string) for true, isn't for false */
                driver__empty?: boolean;
                /** @description Filter: networkClass equal to */
                networkClass?: ("FIREWALL" | "LOADBALANCER" | "ROUTER" | "SERVER" | "SWITCH" | "SWITCHROUTER" | "ACCESSPOINT" | "WIRELESSCONTROLLER" | "CONSOLESERVER" | "UNKNOWN" | "VOICEGATEWAY")[];
                /** @description Filter: networkClass not equal to */
                networkClass__n?: ("FIREWALL" | "LOADBALANCER" | "ROUTER" | "SERVER" | "SWITCH" | "SWITCHROUTER" | "ACCESSPOINT" | "WIRELESSCONTROLLER" | "CONSOLESERVER" | "UNKNOWN" | "VOICEGATEWAY")[];
                /** @description Filter: networkClass is empty (null, or an empty string) for true, isn't for false */
                networkClass__empty?: boolean;
                /** @description Filter: softwareVersion equal to */
                softwareVersion?: string[];
                /** @description Filter: softwareVersion not equal to */
                softwareVersion__n?: string[];
                /** @description Filter: softwareVersion equal to, ignoring the case */
                softwareVersion__ie?: string[];
                /** @description Filter: softwareVersion not equal to, ignoring the case */
                softwareVersion__nie?: string[];
                /** @description Filter: softwareVersion contains, ignoring the case */
                softwareVersion__ic?: string[];
                /** @description Filter: softwareVersion doesn't contain, ignoring the case */
                softwareVersion__nic?: string[];
                /** @description Filter: softwareVersion starts with, ignoring the case */
                softwareVersion__isw?: string[];
                /** @description Filter: softwareVersion doesn't start with, ignoring the case */
                softwareVersion__nisw?: string[];
                /** @description Filter: softwareVersion ends with, ignoring the case */
                softwareVersion__iew?: string[];
                /** @description Filter: softwareVersion doesn't end with, ignoring the case */
                softwareVersion__niew?: string[];
                /** @description Filter: softwareVersion matches the (POSIX) regular expression */
                softwareVersion__regex?: string[];
                /** @description Filter: softwareVersion matches the (POSIX) regular expression, ignoring the case */
                softwareVersion__iregex?: string[];
                /** @description Filter: softwareVersion is empty (null, or an empty string) for true, isn't for false */
                softwareVersion__empty?: boolean;
                /** @description Filter: softwareLevel equal to */
                softwareLevel?: ("GOLD" | "SILVER" | "BRONZE" | "UNKNOWN")[];
                /** @description Filter: softwareLevel not equal to */
                softwareLevel__n?: ("GOLD" | "SILVER" | "BRONZE" | "UNKNOWN")[];
                /** @description Filter: softwareLevel is empty (null, or an empty string) for true, isn't for false */
                softwareLevel__empty?: boolean;
                /** @description Filter: serialNumber equal to */
                serialNumber?: string[];
                /** @description Filter: serialNumber not equal to */
                serialNumber__n?: string[];
                /** @description Filter: serialNumber equal to, ignoring the case */
                serialNumber__ie?: string[];
                /** @description Filter: serialNumber not equal to, ignoring the case */
                serialNumber__nie?: string[];
                /** @description Filter: serialNumber contains, ignoring the case */
                serialNumber__ic?: string[];
                /** @description Filter: serialNumber doesn't contain, ignoring the case */
                serialNumber__nic?: string[];
                /** @description Filter: serialNumber starts with, ignoring the case */
                serialNumber__isw?: string[];
                /** @description Filter: serialNumber doesn't start with, ignoring the case */
                serialNumber__nisw?: string[];
                /** @description Filter: serialNumber ends with, ignoring the case */
                serialNumber__iew?: string[];
                /** @description Filter: serialNumber doesn't end with, ignoring the case */
                serialNumber__niew?: string[];
                /** @description Filter: serialNumber matches the (POSIX) regular expression */
                serialNumber__regex?: string[];
                /** @description Filter: serialNumber matches the (POSIX) regular expression, ignoring the case */
                serialNumber__iregex?: string[];
                /** @description Filter: serialNumber is empty (null, or an empty string) for true, isn't for false */
                serialNumber__empty?: boolean;
                /** @description Filter: location equal to */
                location?: string[];
                /** @description Filter: location not equal to */
                location__n?: string[];
                /** @description Filter: location equal to, ignoring the case */
                location__ie?: string[];
                /** @description Filter: location not equal to, ignoring the case */
                location__nie?: string[];
                /** @description Filter: location contains, ignoring the case */
                location__ic?: string[];
                /** @description Filter: location doesn't contain, ignoring the case */
                location__nic?: string[];
                /** @description Filter: location starts with, ignoring the case */
                location__isw?: string[];
                /** @description Filter: location doesn't start with, ignoring the case */
                location__nisw?: string[];
                /** @description Filter: location ends with, ignoring the case */
                location__iew?: string[];
                /** @description Filter: location doesn't end with, ignoring the case */
                location__niew?: string[];
                /** @description Filter: location matches the (POSIX) regular expression */
                location__regex?: string[];
                /** @description Filter: location matches the (POSIX) regular expression, ignoring the case */
                location__iregex?: string[];
                /** @description Filter: location is empty (null, or an empty string) for true, isn't for false */
                location__empty?: boolean;
                /** @description Filter: contact equal to */
                contact?: string[];
                /** @description Filter: contact not equal to */
                contact__n?: string[];
                /** @description Filter: contact equal to, ignoring the case */
                contact__ie?: string[];
                /** @description Filter: contact not equal to, ignoring the case */
                contact__nie?: string[];
                /** @description Filter: contact contains, ignoring the case */
                contact__ic?: string[];
                /** @description Filter: contact doesn't contain, ignoring the case */
                contact__nic?: string[];
                /** @description Filter: contact starts with, ignoring the case */
                contact__isw?: string[];
                /** @description Filter: contact doesn't start with, ignoring the case */
                contact__nisw?: string[];
                /** @description Filter: contact ends with, ignoring the case */
                contact__iew?: string[];
                /** @description Filter: contact doesn't end with, ignoring the case */
                contact__niew?: string[];
                /** @description Filter: contact matches the (POSIX) regular expression */
                contact__regex?: string[];
                /** @description Filter: contact matches the (POSIX) regular expression, ignoring the case */
                contact__iregex?: string[];
                /** @description Filter: contact is empty (null, or an empty string) for true, isn't for false */
                contact__empty?: boolean;
                /** @description Filter: comments equal to */
                comments?: string[];
                /** @description Filter: comments not equal to */
                comments__n?: string[];
                /** @description Filter: comments equal to, ignoring the case */
                comments__ie?: string[];
                /** @description Filter: comments not equal to, ignoring the case */
                comments__nie?: string[];
                /** @description Filter: comments contains, ignoring the case */
                comments__ic?: string[];
                /** @description Filter: comments doesn't contain, ignoring the case */
                comments__nic?: string[];
                /** @description Filter: comments starts with, ignoring the case */
                comments__isw?: string[];
                /** @description Filter: comments doesn't start with, ignoring the case */
                comments__nisw?: string[];
                /** @description Filter: comments ends with, ignoring the case */
                comments__iew?: string[];
                /** @description Filter: comments doesn't end with, ignoring the case */
                comments__niew?: string[];
                /** @description Filter: comments matches the (POSIX) regular expression */
                comments__regex?: string[];
                /** @description Filter: comments matches the (POSIX) regular expression, ignoring the case */
                comments__iregex?: string[];
                /** @description Filter: comments is empty (null, or an empty string) for true, isn't for false */
                comments__empty?: boolean;
                /** @description Filter: creator equal to */
                creator?: string[];
                /** @description Filter: creator not equal to */
                creator__n?: string[];
                /** @description Filter: creator equal to, ignoring the case */
                creator__ie?: string[];
                /** @description Filter: creator not equal to, ignoring the case */
                creator__nie?: string[];
                /** @description Filter: creator contains, ignoring the case */
                creator__ic?: string[];
                /** @description Filter: creator doesn't contain, ignoring the case */
                creator__nic?: string[];
                /** @description Filter: creator starts with, ignoring the case */
                creator__isw?: string[];
                /** @description Filter: creator doesn't start with, ignoring the case */
                creator__nisw?: string[];
                /** @description Filter: creator ends with, ignoring the case */
                creator__iew?: string[];
                /** @description Filter: creator doesn't end with, ignoring the case */
                creator__niew?: string[];
                /** @description Filter: creator matches the (POSIX) regular expression */
                creator__regex?: string[];
                /** @description Filter: creator matches the (POSIX) regular expression, ignoring the case */
                creator__iregex?: string[];
                /** @description Filter: creator is empty (null, or an empty string) for true, isn't for false */
                creator__empty?: boolean;
                /** @description Filter: cachedIpAddress equal to */
                cachedIpAddress?: string[];
                /** @description Filter: cachedIpAddress not equal to */
                cachedIpAddress__n?: string[];
                /** @description Filter: cachedIpAddress is empty (null, or an empty string) for true, isn't for false */
                cachedIpAddress__empty?: boolean;
                /** @description Filter: cachedIpAddress IP address within the given subnet (10.0.0.0/8) */
                cachedIpAddress__net?: string[];
                /** @description Filter: creationDate equal to */
                creationDate?: string[];
                /** @description Filter: creationDate not equal to */
                creationDate__n?: string[];
                /** @description Filter: creationDate lower than */
                creationDate__lt?: string;
                /** @description Filter: creationDate lower than or equal to */
                creationDate__lte?: string;
                /** @description Filter: creationDate greater than */
                creationDate__gt?: string;
                /** @description Filter: creationDate greater than or equal to */
                creationDate__gte?: string;
                /** @description Filter: creationDate is empty (null, or an empty string) for true, isn't for false */
                creationDate__empty?: boolean;
                /** @description Filter: changeDate equal to */
                changeDate?: string[];
                /** @description Filter: changeDate not equal to */
                changeDate__n?: string[];
                /** @description Filter: changeDate lower than */
                changeDate__lt?: string;
                /** @description Filter: changeDate lower than or equal to */
                changeDate__lte?: string;
                /** @description Filter: changeDate greater than */
                changeDate__gt?: string;
                /** @description Filter: changeDate greater than or equal to */
                changeDate__gte?: string;
                /** @description Filter: changeDate is empty (null, or an empty string) for true, isn't for false */
                changeDate__empty?: boolean;
                /** @description Filter: eolDate equal to */
                eolDate?: string[];
                /** @description Filter: eolDate not equal to */
                eolDate__n?: string[];
                /** @description Filter: eolDate lower than */
                eolDate__lt?: string;
                /** @description Filter: eolDate lower than or equal to */
                eolDate__lte?: string;
                /** @description Filter: eolDate greater than */
                eolDate__gt?: string;
                /** @description Filter: eolDate greater than or equal to */
                eolDate__gte?: string;
                /** @description Filter: eolDate is empty (null, or an empty string) for true, isn't for false */
                eolDate__empty?: boolean;
                /** @description Filter: eosDate equal to */
                eosDate?: string[];
                /** @description Filter: eosDate not equal to */
                eosDate__n?: string[];
                /** @description Filter: eosDate lower than */
                eosDate__lt?: string;
                /** @description Filter: eosDate lower than or equal to */
                eosDate__lte?: string;
                /** @description Filter: eosDate greater than */
                eosDate__gt?: string;
                /** @description Filter: eosDate greater than or equal to */
                eosDate__gte?: string;
                /** @description Filter: eosDate is empty (null, or an empty string) for true, isn't for false */
                eosDate__empty?: boolean;
                /** @description Filter: lastSnapshotSuccessDate equal to */
                lastSnapshotSuccessDate?: string[];
                /** @description Filter: lastSnapshotSuccessDate not equal to */
                lastSnapshotSuccessDate__n?: string[];
                /** @description Filter: lastSnapshotSuccessDate lower than */
                lastSnapshotSuccessDate__lt?: string;
                /** @description Filter: lastSnapshotSuccessDate lower than or equal to */
                lastSnapshotSuccessDate__lte?: string;
                /** @description Filter: lastSnapshotSuccessDate greater than */
                lastSnapshotSuccessDate__gt?: string;
                /** @description Filter: lastSnapshotSuccessDate greater than or equal to */
                lastSnapshotSuccessDate__gte?: string;
                /** @description Filter: lastSnapshotSuccessDate is empty (null, or an empty string) for true, isn't for false */
                lastSnapshotSuccessDate__empty?: boolean;
                /** @description Filter: lastSnapshotFailureDate equal to */
                lastSnapshotFailureDate?: string[];
                /** @description Filter: lastSnapshotFailureDate not equal to */
                lastSnapshotFailureDate__n?: string[];
                /** @description Filter: lastSnapshotFailureDate lower than */
                lastSnapshotFailureDate__lt?: string;
                /** @description Filter: lastSnapshotFailureDate lower than or equal to */
                lastSnapshotFailureDate__lte?: string;
                /** @description Filter: lastSnapshotFailureDate greater than */
                lastSnapshotFailureDate__gt?: string;
                /** @description Filter: lastSnapshotFailureDate greater than or equal to */
                lastSnapshotFailureDate__gte?: string;
                /** @description Filter: lastSnapshotFailureDate is empty (null, or an empty string) for true, isn't for false */
                lastSnapshotFailureDate__empty?: boolean;
                /** @description Filter: group equal to */
                group?: number[];
                /** @description Filter: group not equal to */
                group__n?: number[];
                /** @description Filter: tag equal to */
                tag?: string[];
                /** @description Filter: tag not equal to */
                tag__n?: string[];
                /** @description Filter: tag equal to, ignoring the case */
                tag__ie?: string[];
                /** @description Filter: tag not equal to, ignoring the case */
                tag__nie?: string[];
                /** @description Filter: tag contains, ignoring the case */
                tag__ic?: string[];
                /** @description Filter: tag doesn't contain, ignoring the case */
                tag__nic?: string[];
                /** @description Filter: tag starts with, ignoring the case */
                tag__isw?: string[];
                /** @description Filter: tag doesn't start with, ignoring the case */
                tag__nisw?: string[];
                /** @description Filter: tag is empty (null, or an empty string) for true, isn't for false */
                tag__empty?: boolean;
                /** @description Filter: compliant equal to */
                compliant?: boolean[];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Stats"];
                    "application/xml": components["schemas"]["Stats"];
                    "application/yaml": components["schemas"]["Stats"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
        };
    };
    runDiagnostics: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["TaskExpand"][];
            };
            header?: never;
            path: {
                /** @description Device ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: {
            content: {
                "application/json": components["schemas"]["DiagnosticRunRequest"];
                "application/xml": components["schemas"]["DiagnosticRunRequest"];
                "application/yaml": components["schemas"]["DiagnosticRunRequest"];
            };
        };
        responses: {
            /** @description Accepted (Location: the task doing the work) */
            202: {
                headers: {
                    Location: components["headers"]["Location"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Task"];
                    "application/xml": components["schemas"]["Task"];
                    "application/yaml": components["schemas"]["Task"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
        };
    };
    runScript: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["TaskExpand"][];
            };
            header?: never;
            path: {
                /** @description Device ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["ScriptRunRequest"];
                "application/xml": components["schemas"]["ScriptRunRequest"];
                "application/yaml": components["schemas"]["ScriptRunRequest"];
            };
        };
        responses: {
            /** @description Accepted (Location: the task doing the work) */
            202: {
                headers: {
                    Location: components["headers"]["Location"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Task"];
                    "application/xml": components["schemas"]["Task"];
                    "application/yaml": components["schemas"]["Task"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
        };
    };
    takeSnapshot: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["TaskExpand"][];
            };
            header?: never;
            path: {
                /** @description Device ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: {
            content: {
                "application/json": components["schemas"]["SnapshotRequest"];
                "application/xml": components["schemas"]["SnapshotRequest"];
                "application/yaml": components["schemas"]["SnapshotRequest"];
            };
        };
        responses: {
            /** @description Accepted (Location: the task doing the work) */
            202: {
                headers: {
                    Location: components["headers"]["Location"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Task"];
                    "application/xml": components["schemas"]["Task"];
                    "application/yaml": components["schemas"]["Task"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
        };
    };
    listDeviceTags: {
        parameters: {
            query?: {
                /** @description Position to continue the list from: the cursor of the next link of the previous page (opaque); only the limit and the selection parameters can change from a page to the next one */
                cursor?: components["parameters"]["Cursor"];
                /** @description Number of items of the page (0: all the items); by default, the page size of the server (100 unless configured otherwise) */
                limit?: components["parameters"]["Limit"];
                /** @description Sort fields, comma-separated, - for a descending order */
                sort?: ("name" | "-name" | "deviceCount" | "-deviceCount")[];
                /** @description Free text search; fields: name */
                q?: string;
                /** @description true to count the matching items (in count; not counted by default) */
                count?: components["parameters"]["Count"];
                /** @description View of the items: brief (the declared schema), or full (all the properties of the object) */
                view?: components["parameters"]["ListView"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description Filter: name equal to */
                name?: string[];
                /** @description Filter: name not equal to */
                name__n?: string[];
                /** @description Filter: name equal to, ignoring the case */
                name__ie?: string[];
                /** @description Filter: name not equal to, ignoring the case */
                name__nie?: string[];
                /** @description Filter: name contains, ignoring the case */
                name__ic?: string[];
                /** @description Filter: name doesn't contain, ignoring the case */
                name__nic?: string[];
                /** @description Filter: name starts with, ignoring the case */
                name__isw?: string[];
                /** @description Filter: name doesn't start with, ignoring the case */
                name__nisw?: string[];
                /** @description Filter: name ends with, ignoring the case */
                name__iew?: string[];
                /** @description Filter: name doesn't end with, ignoring the case */
                name__niew?: string[];
                /** @description Filter: deviceCount equal to */
                deviceCount?: number[];
                /** @description Filter: deviceCount not equal to */
                deviceCount__n?: number[];
                /** @description Filter: deviceCount lower than */
                deviceCount__lt?: number;
                /** @description Filter: deviceCount lower than or equal to */
                deviceCount__lte?: number;
                /** @description Filter: deviceCount greater than */
                deviceCount__gt?: number;
                /** @description Filter: deviceCount greater than or equal to */
                deviceCount__gte?: number;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    Link: components["headers"]["Link"];
                    "X-Total-Count": components["headers"]["X-Total-Count"];
                    "Content-Disposition": components["headers"]["Content-Disposition"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ListResponseDeviceTag"];
                    "application/xml": components["schemas"]["ListResponseDeviceTag"];
                    "application/yaml": components["schemas"]["ListResponseDeviceTag"];
                    "text/csv": string;
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": string;
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
        };
    };
    listPartNumbers: {
        parameters: {
            query?: {
                /** @description Position to continue the list from: the cursor of the next link of the previous page (opaque); only the limit and the selection parameters can change from a page to the next one */
                cursor?: components["parameters"]["Cursor"];
                /** @description Number of items of the page (0: all the items); by default, the page size of the server (100 unless configured otherwise) */
                limit?: components["parameters"]["Limit"];
                /** @description Sort fields, comma-separated, - for a descending order */
                sort?: ("partNumber" | "-partNumber" | "moduleCount" | "-moduleCount")[];
                /** @description Free text search; fields: partNumber */
                q?: string;
                /** @description true to count the matching items (in count; not counted by default) */
                count?: components["parameters"]["Count"];
                /** @description View of the items: brief (the declared schema), or full (all the properties of the object) */
                view?: components["parameters"]["ListView"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description Filter: partNumber equal to */
                partNumber?: string[];
                /** @description Filter: partNumber not equal to */
                partNumber__n?: string[];
                /** @description Filter: partNumber equal to, ignoring the case */
                partNumber__ie?: string[];
                /** @description Filter: partNumber not equal to, ignoring the case */
                partNumber__nie?: string[];
                /** @description Filter: partNumber contains, ignoring the case */
                partNumber__ic?: string[];
                /** @description Filter: partNumber doesn't contain, ignoring the case */
                partNumber__nic?: string[];
                /** @description Filter: partNumber starts with, ignoring the case */
                partNumber__isw?: string[];
                /** @description Filter: partNumber doesn't start with, ignoring the case */
                partNumber__nisw?: string[];
                /** @description Filter: partNumber ends with, ignoring the case */
                partNumber__iew?: string[];
                /** @description Filter: partNumber doesn't end with, ignoring the case */
                partNumber__niew?: string[];
                /** @description Filter: moduleCount equal to */
                moduleCount?: number[];
                /** @description Filter: moduleCount not equal to */
                moduleCount__n?: number[];
                /** @description Filter: moduleCount lower than */
                moduleCount__lt?: number;
                /** @description Filter: moduleCount lower than or equal to */
                moduleCount__lte?: number;
                /** @description Filter: moduleCount greater than */
                moduleCount__gt?: number;
                /** @description Filter: moduleCount greater than or equal to */
                moduleCount__gte?: number;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    Link: components["headers"]["Link"];
                    "X-Total-Count": components["headers"]["X-Total-Count"];
                    "Content-Disposition": components["headers"]["Content-Disposition"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ListResponsePartNumber"];
                    "application/xml": components["schemas"]["ListResponsePartNumber"];
                    "application/yaml": components["schemas"]["ListResponsePartNumber"];
                    "text/csv": string;
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": string;
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
        };
    };
    listSoftwareVersions: {
        parameters: {
            query?: {
                /** @description Position to continue the list from: the cursor of the next link of the previous page (opaque); only the limit and the selection parameters can change from a page to the next one */
                cursor?: components["parameters"]["Cursor"];
                /** @description Number of items of the page (0: all the items); by default, the page size of the server (100 unless configured otherwise) */
                limit?: components["parameters"]["Limit"];
                /** @description Sort fields, comma-separated, - for a descending order */
                sort?: ("version" | "-version" | "deviceCount" | "-deviceCount")[];
                /** @description Free text search; fields: version */
                q?: string;
                /** @description true to count the matching items (in count; not counted by default) */
                count?: components["parameters"]["Count"];
                /** @description View of the items: brief (the declared schema), or full (all the properties of the object) */
                view?: components["parameters"]["ListView"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description Filter: version equal to */
                version?: string[];
                /** @description Filter: version not equal to */
                version__n?: string[];
                /** @description Filter: version equal to, ignoring the case */
                version__ie?: string[];
                /** @description Filter: version not equal to, ignoring the case */
                version__nie?: string[];
                /** @description Filter: version contains, ignoring the case */
                version__ic?: string[];
                /** @description Filter: version doesn't contain, ignoring the case */
                version__nic?: string[];
                /** @description Filter: version starts with, ignoring the case */
                version__isw?: string[];
                /** @description Filter: version doesn't start with, ignoring the case */
                version__nisw?: string[];
                /** @description Filter: version ends with, ignoring the case */
                version__iew?: string[];
                /** @description Filter: version doesn't end with, ignoring the case */
                version__niew?: string[];
                /** @description Filter: deviceCount equal to */
                deviceCount?: number[];
                /** @description Filter: deviceCount not equal to */
                deviceCount__n?: number[];
                /** @description Filter: deviceCount lower than */
                deviceCount__lt?: number;
                /** @description Filter: deviceCount lower than or equal to */
                deviceCount__lte?: number;
                /** @description Filter: deviceCount greater than */
                deviceCount__gt?: number;
                /** @description Filter: deviceCount greater than or equal to */
                deviceCount__gte?: number;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    Link: components["headers"]["Link"];
                    "X-Total-Count": components["headers"]["X-Total-Count"];
                    "Content-Disposition": components["headers"]["Content-Disposition"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ListResponseSoftwareVersion"];
                    "application/xml": components["schemas"]["ListResponseSoftwareVersion"];
                    "application/yaml": components["schemas"]["ListResponseSoftwareVersion"];
                    "text/csv": string;
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": string;
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
        };
    };
    listDiagnostics: {
        parameters: {
            query?: {
                /** @description Position to continue the list from: the cursor of the next link of the previous page (opaque); only the limit and the selection parameters can change from a page to the next one */
                cursor?: components["parameters"]["Cursor"];
                /** @description Number of items of the page (0: all the items); by default, the page size of the server (100 unless configured otherwise) */
                limit?: components["parameters"]["Limit"];
                /** @description Sort fields, comma-separated, - for a descending order */
                sort?: ("id" | "-id" | "name" | "-name" | "type" | "-type" | "resultType" | "-resultType" | "enabled" | "-enabled" | "driver" | "-driver")[];
                /** @description Free text search; fields: name */
                q?: string;
                /** @description true to count the matching items (in count; not counted by default) */
                count?: components["parameters"]["Count"];
                /** @description View of the items: brief (the declared schema), or full (all the properties of the object) */
                view?: components["parameters"]["ListView"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["DiagnosticExpand"][];
                /** @description Filter: id equal to */
                id?: number[];
                /** @description Filter: id not equal to */
                id__n?: number[];
                /** @description Filter: id lower than */
                id__lt?: number;
                /** @description Filter: id lower than or equal to */
                id__lte?: number;
                /** @description Filter: id greater than */
                id__gt?: number;
                /** @description Filter: id greater than or equal to */
                id__gte?: number;
                /** @description Filter: name equal to */
                name?: string[];
                /** @description Filter: name not equal to */
                name__n?: string[];
                /** @description Filter: name equal to, ignoring the case */
                name__ie?: string[];
                /** @description Filter: name not equal to, ignoring the case */
                name__nie?: string[];
                /** @description Filter: name contains, ignoring the case */
                name__ic?: string[];
                /** @description Filter: name doesn't contain, ignoring the case */
                name__nic?: string[];
                /** @description Filter: name starts with, ignoring the case */
                name__isw?: string[];
                /** @description Filter: name doesn't start with, ignoring the case */
                name__nisw?: string[];
                /** @description Filter: name ends with, ignoring the case */
                name__iew?: string[];
                /** @description Filter: name doesn't end with, ignoring the case */
                name__niew?: string[];
                /** @description Filter: name matches the (POSIX) regular expression */
                name__regex?: string[];
                /** @description Filter: name matches the (POSIX) regular expression, ignoring the case */
                name__iregex?: string[];
                /** @description Filter: name is empty (null, or an empty string) for true, isn't for false */
                name__empty?: boolean;
                /** @description Filter: type equal to */
                type?: ("JAVASCRIPT" | "PYTHON" | "SIMPLE")[];
                /** @description Filter: type not equal to */
                type__n?: ("JAVASCRIPT" | "PYTHON" | "SIMPLE")[];
                /** @description Filter: type is empty (null, or an empty string) for true, isn't for false */
                type__empty?: boolean;
                /** @description Filter: resultType equal to */
                resultType?: ("BINARY" | "LONGTEXT" | "NUMERIC" | "TEXT")[];
                /** @description Filter: resultType not equal to */
                resultType__n?: ("BINARY" | "LONGTEXT" | "NUMERIC" | "TEXT")[];
                /** @description Filter: resultType is empty (null, or an empty string) for true, isn't for false */
                resultType__empty?: boolean;
                /** @description Filter: enabled equal to */
                enabled?: boolean[];
                /** @description Filter: targetGroup equal to */
                targetGroup?: number[];
                /** @description Filter: targetGroup not equal to */
                targetGroup__n?: number[];
                /** @description Filter: targetGroup is empty (null, or an empty string) for true, isn't for false */
                targetGroup__empty?: boolean;
                /** @description Filter: driver equal to */
                driver?: string[];
                /** @description Filter: driver not equal to */
                driver__n?: string[];
                /** @description Filter: driver equal to, ignoring the case */
                driver__ie?: string[];
                /** @description Filter: driver not equal to, ignoring the case */
                driver__nie?: string[];
                /** @description Filter: driver contains, ignoring the case */
                driver__ic?: string[];
                /** @description Filter: driver doesn't contain, ignoring the case */
                driver__nic?: string[];
                /** @description Filter: driver starts with, ignoring the case */
                driver__isw?: string[];
                /** @description Filter: driver doesn't start with, ignoring the case */
                driver__nisw?: string[];
                /** @description Filter: driver ends with, ignoring the case */
                driver__iew?: string[];
                /** @description Filter: driver doesn't end with, ignoring the case */
                driver__niew?: string[];
                /** @description Filter: driver matches the (POSIX) regular expression */
                driver__regex?: string[];
                /** @description Filter: driver matches the (POSIX) regular expression, ignoring the case */
                driver__iregex?: string[];
                /** @description Filter: driver is empty (null, or an empty string) for true, isn't for false */
                driver__empty?: boolean;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    Link: components["headers"]["Link"];
                    "X-Total-Count": components["headers"]["X-Total-Count"];
                    "Content-Disposition": components["headers"]["Content-Disposition"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ListResponseDiagnostic"];
                    "application/xml": components["schemas"]["ListResponseDiagnostic"];
                    "application/yaml": components["schemas"]["ListResponseDiagnostic"];
                    "text/csv": string;
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": string;
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
        };
    };
    createDiagnostic: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["DiagnosticExpand"][];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["DiagnosticRequest"];
                "application/xml": components["schemas"]["DiagnosticRequest"];
                "application/yaml": components["schemas"]["DiagnosticRequest"];
            };
        };
        responses: {
            /** @description Created (Location: the new object) */
            201: {
                headers: {
                    Location: components["headers"]["Location"];
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Diagnostic"];
                    "application/xml": components["schemas"]["Diagnostic"];
                    "application/yaml": components["schemas"]["Diagnostic"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            409: components["responses"]["Conflict"];
        };
    };
    getDiagnostic: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["DiagnosticExpand"][];
            };
            header?: never;
            path: {
                /** @description Diagnostic ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Diagnostic"];
                    "application/xml": components["schemas"]["Diagnostic"];
                    "application/yaml": components["schemas"]["Diagnostic"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            404: components["responses"]["NotFound"];
        };
    };
    replaceDiagnostic: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["DiagnosticExpand"][];
            };
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description Diagnostic ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["DiagnosticRequest"];
                "application/xml": components["schemas"]["DiagnosticRequest"];
                "application/yaml": components["schemas"]["DiagnosticRequest"];
            };
        };
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Diagnostic"];
                    "application/xml": components["schemas"]["Diagnostic"];
                    "application/yaml": components["schemas"]["Diagnostic"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    deleteDiagnostic: {
        parameters: {
            query?: never;
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description Diagnostic ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description No content */
            204: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    updateDiagnostic: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["DiagnosticExpand"][];
            };
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description Diagnostic ID */
                id: number;
            };
            cookie?: never;
        };
        /** @description The properties to change */
        requestBody: {
            content: {
                "application/merge-patch+json": components["schemas"]["DiagnosticPatch"];
                "application/json": components["schemas"]["DiagnosticPatch"];
                "application/xml": components["schemas"]["DiagnosticPatch"];
                "application/yaml": components["schemas"]["DiagnosticPatch"];
            };
        };
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Diagnostic"];
                    "application/xml": components["schemas"]["Diagnostic"];
                    "application/yaml": components["schemas"]["Diagnostic"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    listDiagnosticResults: {
        parameters: {
            query?: {
                /** @description Position to continue the list from: the cursor of the next link of the previous page (opaque); only the limit and the selection parameters can change from a page to the next one */
                cursor?: components["parameters"]["Cursor"];
                /** @description Number of items of the page (0: all the items); by default, the page size of the server (100 unless configured otherwise) */
                limit?: components["parameters"]["Limit"];
                /** @description Sort fields, comma-separated, - for a descending order */
                sort?: ("id" | "-id" | "diagnosticName" | "-diagnosticName" | "type" | "-type" | "creationDate" | "-creationDate" | "lastCheckDate" | "-lastCheckDate")[];
                /** @description Free text search; fields: diagnosticName */
                q?: string;
                /** @description true to count the matching items (in count; not counted by default) */
                count?: components["parameters"]["Count"];
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["DiagnosticResultExpand"][];
                /** @description Filter: id equal to */
                id?: number[];
                /** @description Filter: id not equal to */
                id__n?: number[];
                /** @description Filter: id lower than */
                id__lt?: number;
                /** @description Filter: id lower than or equal to */
                id__lte?: number;
                /** @description Filter: id greater than */
                id__gt?: number;
                /** @description Filter: id greater than or equal to */
                id__gte?: number;
                /** @description Filter: diagnostic equal to */
                diagnostic?: number[];
                /** @description Filter: diagnostic not equal to */
                diagnostic__n?: number[];
                /** @description Filter: diagnostic is empty (null, or an empty string) for true, isn't for false */
                diagnostic__empty?: boolean;
                /** @description Filter: diagnosticName equal to */
                diagnosticName?: string[];
                /** @description Filter: diagnosticName not equal to */
                diagnosticName__n?: string[];
                /** @description Filter: diagnosticName equal to, ignoring the case */
                diagnosticName__ie?: string[];
                /** @description Filter: diagnosticName not equal to, ignoring the case */
                diagnosticName__nie?: string[];
                /** @description Filter: diagnosticName contains, ignoring the case */
                diagnosticName__ic?: string[];
                /** @description Filter: diagnosticName doesn't contain, ignoring the case */
                diagnosticName__nic?: string[];
                /** @description Filter: diagnosticName starts with, ignoring the case */
                diagnosticName__isw?: string[];
                /** @description Filter: diagnosticName doesn't start with, ignoring the case */
                diagnosticName__nisw?: string[];
                /** @description Filter: diagnosticName ends with, ignoring the case */
                diagnosticName__iew?: string[];
                /** @description Filter: diagnosticName doesn't end with, ignoring the case */
                diagnosticName__niew?: string[];
                /** @description Filter: diagnosticName matches the (POSIX) regular expression */
                diagnosticName__regex?: string[];
                /** @description Filter: diagnosticName matches the (POSIX) regular expression, ignoring the case */
                diagnosticName__iregex?: string[];
                /** @description Filter: diagnosticName is empty (null, or an empty string) for true, isn't for false */
                diagnosticName__empty?: boolean;
                /** @description Filter: type equal to */
                type?: ("BINARY" | "LONGTEXT" | "NUMERIC" | "TEXT")[];
                /** @description Filter: type not equal to */
                type__n?: ("BINARY" | "LONGTEXT" | "NUMERIC" | "TEXT")[];
                /** @description Filter: type is empty (null, or an empty string) for true, isn't for false */
                type__empty?: boolean;
                /** @description Filter: creationDate equal to */
                creationDate?: string[];
                /** @description Filter: creationDate not equal to */
                creationDate__n?: string[];
                /** @description Filter: creationDate lower than */
                creationDate__lt?: string;
                /** @description Filter: creationDate lower than or equal to */
                creationDate__lte?: string;
                /** @description Filter: creationDate greater than */
                creationDate__gt?: string;
                /** @description Filter: creationDate greater than or equal to */
                creationDate__gte?: string;
                /** @description Filter: creationDate is empty (null, or an empty string) for true, isn't for false */
                creationDate__empty?: boolean;
                /** @description Filter: lastCheckDate equal to */
                lastCheckDate?: string[];
                /** @description Filter: lastCheckDate not equal to */
                lastCheckDate__n?: string[];
                /** @description Filter: lastCheckDate lower than */
                lastCheckDate__lt?: string;
                /** @description Filter: lastCheckDate lower than or equal to */
                lastCheckDate__lte?: string;
                /** @description Filter: lastCheckDate greater than */
                lastCheckDate__gt?: string;
                /** @description Filter: lastCheckDate greater than or equal to */
                lastCheckDate__gte?: string;
                /** @description Filter: lastCheckDate is empty (null, or an empty string) for true, isn't for false */
                lastCheckDate__empty?: boolean;
            };
            header?: never;
            path: {
                /** @description Device ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    Link: components["headers"]["Link"];
                    "X-Total-Count": components["headers"]["X-Total-Count"];
                    "Content-Disposition": components["headers"]["Content-Disposition"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ListResponseDiagnosticResult"];
                    "application/xml": components["schemas"]["ListResponseDiagnosticResult"];
                    "application/yaml": components["schemas"]["ListResponseDiagnosticResult"];
                    "text/csv": string;
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": string;
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            404: components["responses"]["NotFound"];
        };
    };
    listDomains: {
        parameters: {
            query?: {
                /** @description Position to continue the list from: the cursor of the next link of the previous page (opaque); only the limit and the selection parameters can change from a page to the next one */
                cursor?: components["parameters"]["Cursor"];
                /** @description Number of items of the page (0: all the items); by default, the page size of the server (100 unless configured otherwise) */
                limit?: components["parameters"]["Limit"];
                /** @description Sort fields, comma-separated, - for a descending order */
                sort?: ("id" | "-id" | "name" | "-name" | "changeDate" | "-changeDate")[];
                /** @description Free text search; fields: name, description */
                q?: string;
                /** @description true to count the matching items (in count; not counted by default) */
                count?: components["parameters"]["Count"];
                /** @description View of the items: brief (the declared schema), or full (all the properties of the object) */
                view?: components["parameters"]["ListView"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description Filter: id equal to */
                id?: number[];
                /** @description Filter: id not equal to */
                id__n?: number[];
                /** @description Filter: id lower than */
                id__lt?: number;
                /** @description Filter: id lower than or equal to */
                id__lte?: number;
                /** @description Filter: id greater than */
                id__gt?: number;
                /** @description Filter: id greater than or equal to */
                id__gte?: number;
                /** @description Filter: name equal to */
                name?: string[];
                /** @description Filter: name not equal to */
                name__n?: string[];
                /** @description Filter: name equal to, ignoring the case */
                name__ie?: string[];
                /** @description Filter: name not equal to, ignoring the case */
                name__nie?: string[];
                /** @description Filter: name contains, ignoring the case */
                name__ic?: string[];
                /** @description Filter: name doesn't contain, ignoring the case */
                name__nic?: string[];
                /** @description Filter: name starts with, ignoring the case */
                name__isw?: string[];
                /** @description Filter: name doesn't start with, ignoring the case */
                name__nisw?: string[];
                /** @description Filter: name ends with, ignoring the case */
                name__iew?: string[];
                /** @description Filter: name doesn't end with, ignoring the case */
                name__niew?: string[];
                /** @description Filter: name matches the (POSIX) regular expression */
                name__regex?: string[];
                /** @description Filter: name matches the (POSIX) regular expression, ignoring the case */
                name__iregex?: string[];
                /** @description Filter: name is empty (null, or an empty string) for true, isn't for false */
                name__empty?: boolean;
                /** @description Filter: description equal to */
                description?: string[];
                /** @description Filter: description not equal to */
                description__n?: string[];
                /** @description Filter: description equal to, ignoring the case */
                description__ie?: string[];
                /** @description Filter: description not equal to, ignoring the case */
                description__nie?: string[];
                /** @description Filter: description contains, ignoring the case */
                description__ic?: string[];
                /** @description Filter: description doesn't contain, ignoring the case */
                description__nic?: string[];
                /** @description Filter: description starts with, ignoring the case */
                description__isw?: string[];
                /** @description Filter: description doesn't start with, ignoring the case */
                description__nisw?: string[];
                /** @description Filter: description ends with, ignoring the case */
                description__iew?: string[];
                /** @description Filter: description doesn't end with, ignoring the case */
                description__niew?: string[];
                /** @description Filter: description matches the (POSIX) regular expression */
                description__regex?: string[];
                /** @description Filter: description matches the (POSIX) regular expression, ignoring the case */
                description__iregex?: string[];
                /** @description Filter: description is empty (null, or an empty string) for true, isn't for false */
                description__empty?: boolean;
                /** @description Filter: server4Address equal to */
                server4Address?: string[];
                /** @description Filter: server4Address not equal to */
                server4Address__n?: string[];
                /** @description Filter: server4Address is empty (null, or an empty string) for true, isn't for false */
                server4Address__empty?: boolean;
                /** @description Filter: server4Address IP address within the given subnet (10.0.0.0/8) */
                server4Address__net?: string[];
                /** @description Filter: server6Address equal to */
                server6Address?: string[];
                /** @description Filter: server6Address not equal to */
                server6Address__n?: string[];
                /** @description Filter: server6Address is empty (null, or an empty string) for true, isn't for false */
                server6Address__empty?: boolean;
                /** @description Filter: server6Address IP address within the given subnet (10.0.0.0/8) */
                server6Address__net?: string[];
                /** @description Filter: changeDate equal to */
                changeDate?: string[];
                /** @description Filter: changeDate not equal to */
                changeDate__n?: string[];
                /** @description Filter: changeDate lower than */
                changeDate__lt?: string;
                /** @description Filter: changeDate lower than or equal to */
                changeDate__lte?: string;
                /** @description Filter: changeDate greater than */
                changeDate__gt?: string;
                /** @description Filter: changeDate greater than or equal to */
                changeDate__gte?: string;
                /** @description Filter: changeDate is empty (null, or an empty string) for true, isn't for false */
                changeDate__empty?: boolean;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    Link: components["headers"]["Link"];
                    "X-Total-Count": components["headers"]["X-Total-Count"];
                    "Content-Disposition": components["headers"]["Content-Disposition"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ListResponseDomain"];
                    "application/xml": components["schemas"]["ListResponseDomain"];
                    "application/yaml": components["schemas"]["ListResponseDomain"];
                    "text/csv": string;
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": string;
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
        };
    };
    createDomain: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["DomainRequest"];
                "application/xml": components["schemas"]["DomainRequest"];
                "application/yaml": components["schemas"]["DomainRequest"];
            };
        };
        responses: {
            /** @description Created (Location: the new object) */
            201: {
                headers: {
                    Location: components["headers"]["Location"];
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Domain"];
                    "application/xml": components["schemas"]["Domain"];
                    "application/yaml": components["schemas"]["Domain"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            409: components["responses"]["Conflict"];
        };
    };
    getDomain: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
            };
            header?: never;
            path: {
                /** @description Domain ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Domain"];
                    "application/xml": components["schemas"]["Domain"];
                    "application/yaml": components["schemas"]["Domain"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            404: components["responses"]["NotFound"];
        };
    };
    replaceDomain: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
            };
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description Domain ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["DomainRequest"];
                "application/xml": components["schemas"]["DomainRequest"];
                "application/yaml": components["schemas"]["DomainRequest"];
            };
        };
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Domain"];
                    "application/xml": components["schemas"]["Domain"];
                    "application/yaml": components["schemas"]["Domain"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    deleteDomain: {
        parameters: {
            query?: never;
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description Domain ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description No content */
            204: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    updateDomain: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
            };
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description Domain ID */
                id: number;
            };
            cookie?: never;
        };
        /** @description The properties to change */
        requestBody: {
            content: {
                "application/merge-patch+json": components["schemas"]["DomainPatch"];
                "application/json": components["schemas"]["DomainPatch"];
                "application/xml": components["schemas"]["DomainPatch"];
                "application/yaml": components["schemas"]["DomainPatch"];
            };
        };
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Domain"];
                    "application/xml": components["schemas"]["Domain"];
                    "application/yaml": components["schemas"]["Domain"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    listGroups: {
        parameters: {
            query?: {
                /** @description Position to continue the list from: the cursor of the next link of the previous page (opaque); only the limit and the selection parameters can change from a page to the next one */
                cursor?: components["parameters"]["Cursor"];
                /** @description Number of items of the page (0: all the items); by default, the page size of the server (100 unless configured otherwise) */
                limit?: components["parameters"]["Limit"];
                /** @description Sort fields, comma-separated, - for a descending order */
                sort?: ("id" | "-id" | "name" | "-name" | "folder" | "-folder" | "type" | "-type" | "changeDate" | "-changeDate")[];
                /** @description Free text search; fields: name, folder, query */
                q?: string;
                /** @description true to count the matching items (in count; not counted by default) */
                count?: components["parameters"]["Count"];
                /** @description View of the items: brief (the declared schema), or full (all the properties of the object) */
                view?: components["parameters"]["ListView"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description Filter: id equal to */
                id?: number[];
                /** @description Filter: id not equal to */
                id__n?: number[];
                /** @description Filter: id lower than */
                id__lt?: number;
                /** @description Filter: id lower than or equal to */
                id__lte?: number;
                /** @description Filter: id greater than */
                id__gt?: number;
                /** @description Filter: id greater than or equal to */
                id__gte?: number;
                /** @description Filter: name equal to */
                name?: string[];
                /** @description Filter: name not equal to */
                name__n?: string[];
                /** @description Filter: name equal to, ignoring the case */
                name__ie?: string[];
                /** @description Filter: name not equal to, ignoring the case */
                name__nie?: string[];
                /** @description Filter: name contains, ignoring the case */
                name__ic?: string[];
                /** @description Filter: name doesn't contain, ignoring the case */
                name__nic?: string[];
                /** @description Filter: name starts with, ignoring the case */
                name__isw?: string[];
                /** @description Filter: name doesn't start with, ignoring the case */
                name__nisw?: string[];
                /** @description Filter: name ends with, ignoring the case */
                name__iew?: string[];
                /** @description Filter: name doesn't end with, ignoring the case */
                name__niew?: string[];
                /** @description Filter: name matches the (POSIX) regular expression */
                name__regex?: string[];
                /** @description Filter: name matches the (POSIX) regular expression, ignoring the case */
                name__iregex?: string[];
                /** @description Filter: name is empty (null, or an empty string) for true, isn't for false */
                name__empty?: boolean;
                /** @description Filter: folder equal to */
                folder?: string[];
                /** @description Filter: folder not equal to */
                folder__n?: string[];
                /** @description Filter: folder equal to, ignoring the case */
                folder__ie?: string[];
                /** @description Filter: folder not equal to, ignoring the case */
                folder__nie?: string[];
                /** @description Filter: folder contains, ignoring the case */
                folder__ic?: string[];
                /** @description Filter: folder doesn't contain, ignoring the case */
                folder__nic?: string[];
                /** @description Filter: folder starts with, ignoring the case */
                folder__isw?: string[];
                /** @description Filter: folder doesn't start with, ignoring the case */
                folder__nisw?: string[];
                /** @description Filter: folder ends with, ignoring the case */
                folder__iew?: string[];
                /** @description Filter: folder doesn't end with, ignoring the case */
                folder__niew?: string[];
                /** @description Filter: folder matches the (POSIX) regular expression */
                folder__regex?: string[];
                /** @description Filter: folder matches the (POSIX) regular expression, ignoring the case */
                folder__iregex?: string[];
                /** @description Filter: folder is empty (null, or an empty string) for true, isn't for false */
                folder__empty?: boolean;
                /** @description Filter: type equal to */
                type?: ("STATIC" | "DYNAMIC")[];
                /** @description Filter: type not equal to */
                type__n?: ("STATIC" | "DYNAMIC")[];
                /** @description Filter: type is empty (null, or an empty string) for true, isn't for false */
                type__empty?: boolean;
                /** @description Filter: hiddenFromReports equal to */
                hiddenFromReports?: boolean[];
                /** @description Filter: query equal to */
                query?: string[];
                /** @description Filter: query not equal to */
                query__n?: string[];
                /** @description Filter: query equal to, ignoring the case */
                query__ie?: string[];
                /** @description Filter: query not equal to, ignoring the case */
                query__nie?: string[];
                /** @description Filter: query contains, ignoring the case */
                query__ic?: string[];
                /** @description Filter: query doesn't contain, ignoring the case */
                query__nic?: string[];
                /** @description Filter: query starts with, ignoring the case */
                query__isw?: string[];
                /** @description Filter: query doesn't start with, ignoring the case */
                query__nisw?: string[];
                /** @description Filter: query ends with, ignoring the case */
                query__iew?: string[];
                /** @description Filter: query doesn't end with, ignoring the case */
                query__niew?: string[];
                /** @description Filter: query matches the (POSIX) regular expression */
                query__regex?: string[];
                /** @description Filter: query matches the (POSIX) regular expression, ignoring the case */
                query__iregex?: string[];
                /** @description Filter: query is empty (null, or an empty string) for true, isn't for false */
                query__empty?: boolean;
                /** @description Filter: changeDate equal to */
                changeDate?: string[];
                /** @description Filter: changeDate not equal to */
                changeDate__n?: string[];
                /** @description Filter: changeDate lower than */
                changeDate__lt?: string;
                /** @description Filter: changeDate lower than or equal to */
                changeDate__lte?: string;
                /** @description Filter: changeDate greater than */
                changeDate__gt?: string;
                /** @description Filter: changeDate greater than or equal to */
                changeDate__gte?: string;
                /** @description Filter: changeDate is empty (null, or an empty string) for true, isn't for false */
                changeDate__empty?: boolean;
                /** @description Filter: device equal to */
                device?: number[];
                /** @description Filter: device not equal to */
                device__n?: number[];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    Link: components["headers"]["Link"];
                    "X-Total-Count": components["headers"]["X-Total-Count"];
                    "Content-Disposition": components["headers"]["Content-Disposition"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ListResponseGroup"];
                    "application/xml": components["schemas"]["ListResponseGroup"];
                    "application/yaml": components["schemas"]["ListResponseGroup"];
                    "text/csv": string;
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": string;
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
        };
    };
    createGroup: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["GroupRequest"];
                "application/xml": components["schemas"]["GroupRequest"];
                "application/yaml": components["schemas"]["GroupRequest"];
            };
        };
        responses: {
            /** @description Created (Location: the new object) */
            201: {
                headers: {
                    Location: components["headers"]["Location"];
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Group"];
                    "application/xml": components["schemas"]["Group"];
                    "application/yaml": components["schemas"]["Group"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            409: components["responses"]["Conflict"];
        };
    };
    getGroup: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
            };
            header?: never;
            path: {
                /** @description Group ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Group"];
                    "application/xml": components["schemas"]["Group"];
                    "application/yaml": components["schemas"]["Group"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            404: components["responses"]["NotFound"];
        };
    };
    replaceGroup: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
            };
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description Group ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["GroupRequest"];
                "application/xml": components["schemas"]["GroupRequest"];
                "application/yaml": components["schemas"]["GroupRequest"];
            };
        };
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Group"];
                    "application/xml": components["schemas"]["Group"];
                    "application/yaml": components["schemas"]["Group"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    deleteGroup: {
        parameters: {
            query?: never;
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description Group ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description No content */
            204: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    updateGroup: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
            };
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description Group ID */
                id: number;
            };
            cookie?: never;
        };
        /** @description The properties to change */
        requestBody: {
            content: {
                "application/merge-patch+json": components["schemas"]["GroupPatch"];
                "application/json": components["schemas"]["GroupPatch"];
                "application/xml": components["schemas"]["GroupPatch"];
                "application/yaml": components["schemas"]["GroupPatch"];
            };
        };
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Group"];
                    "application/xml": components["schemas"]["Group"];
                    "application/yaml": components["schemas"]["Group"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    listGroupDevices: {
        parameters: {
            query?: {
                /** @description Device search query, in the Netshot query language */
                query?: string;
                /** @description Position to continue the list from: the cursor of the next link of the previous page (opaque); only the limit and the selection parameters can change from a page to the next one */
                cursor?: components["parameters"]["Cursor"];
                /** @description Number of items of the page (0: all the items); by default, the page size of the server (100 unless configured otherwise) */
                limit?: components["parameters"]["Limit"];
                /** @description Sort fields, comma-separated, - for a descending order */
                sort?: ("id" | "-id" | "name" | "-name" | "mgmtAddress" | "-mgmtAddress" | "status" | "-status" | "family" | "-family" | "driver" | "-driver" | "networkClass" | "-networkClass" | "softwareVersion" | "-softwareVersion" | "softwareLevel" | "-softwareLevel" | "serialNumber" | "-serialNumber" | "location" | "-location" | "contact" | "-contact" | "creator" | "-creator" | "creationDate" | "-creationDate" | "changeDate" | "-changeDate" | "eolDate" | "-eolDate" | "eosDate" | "-eosDate" | "lastSnapshotSuccessDate" | "-lastSnapshotSuccessDate" | "lastSnapshotFailureDate" | "-lastSnapshotFailureDate")[];
                /** @description Free text search; fields: name, mgmtAddress, family, softwareVersion, serialNumber, location, contact, comments */
                q?: string;
                /** @description true to count the matching items (in count; not counted by default) */
                count?: components["parameters"]["Count"];
                /** @description View of the items: brief (the declared schema), or full (all the properties of the object) */
                view?: components["parameters"]["ListView"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["DeviceExpand"][];
                /** @description Filter: id equal to */
                id?: number[];
                /** @description Filter: id not equal to */
                id__n?: number[];
                /** @description Filter: id lower than */
                id__lt?: number;
                /** @description Filter: id lower than or equal to */
                id__lte?: number;
                /** @description Filter: id greater than */
                id__gt?: number;
                /** @description Filter: id greater than or equal to */
                id__gte?: number;
                /** @description Filter: name equal to */
                name?: string[];
                /** @description Filter: name not equal to */
                name__n?: string[];
                /** @description Filter: name equal to, ignoring the case */
                name__ie?: string[];
                /** @description Filter: name not equal to, ignoring the case */
                name__nie?: string[];
                /** @description Filter: name contains, ignoring the case */
                name__ic?: string[];
                /** @description Filter: name doesn't contain, ignoring the case */
                name__nic?: string[];
                /** @description Filter: name starts with, ignoring the case */
                name__isw?: string[];
                /** @description Filter: name doesn't start with, ignoring the case */
                name__nisw?: string[];
                /** @description Filter: name ends with, ignoring the case */
                name__iew?: string[];
                /** @description Filter: name doesn't end with, ignoring the case */
                name__niew?: string[];
                /** @description Filter: name matches the (POSIX) regular expression */
                name__regex?: string[];
                /** @description Filter: name matches the (POSIX) regular expression, ignoring the case */
                name__iregex?: string[];
                /** @description Filter: name is empty (null, or an empty string) for true, isn't for false */
                name__empty?: boolean;
                /** @description Filter: mgmtAddress equal to */
                mgmtAddress?: string[];
                /** @description Filter: mgmtAddress not equal to */
                mgmtAddress__n?: string[];
                /** @description Filter: mgmtAddress equal to, ignoring the case */
                mgmtAddress__ie?: string[];
                /** @description Filter: mgmtAddress not equal to, ignoring the case */
                mgmtAddress__nie?: string[];
                /** @description Filter: mgmtAddress contains, ignoring the case */
                mgmtAddress__ic?: string[];
                /** @description Filter: mgmtAddress doesn't contain, ignoring the case */
                mgmtAddress__nic?: string[];
                /** @description Filter: mgmtAddress starts with, ignoring the case */
                mgmtAddress__isw?: string[];
                /** @description Filter: mgmtAddress doesn't start with, ignoring the case */
                mgmtAddress__nisw?: string[];
                /** @description Filter: mgmtAddress ends with, ignoring the case */
                mgmtAddress__iew?: string[];
                /** @description Filter: mgmtAddress doesn't end with, ignoring the case */
                mgmtAddress__niew?: string[];
                /** @description Filter: mgmtAddress matches the (POSIX) regular expression */
                mgmtAddress__regex?: string[];
                /** @description Filter: mgmtAddress matches the (POSIX) regular expression, ignoring the case */
                mgmtAddress__iregex?: string[];
                /** @description Filter: mgmtAddress is empty (null, or an empty string) for true, isn't for false */
                mgmtAddress__empty?: boolean;
                /** @description Filter: status equal to */
                status?: ("DISABLED" | "INPRODUCTION" | "PREPRODUCTION")[];
                /** @description Filter: status not equal to */
                status__n?: ("DISABLED" | "INPRODUCTION" | "PREPRODUCTION")[];
                /** @description Filter: status is empty (null, or an empty string) for true, isn't for false */
                status__empty?: boolean;
                /** @description Filter: mgmtDomain equal to */
                mgmtDomain?: number[];
                /** @description Filter: mgmtDomain not equal to */
                mgmtDomain__n?: number[];
                /** @description Filter: mgmtDomain is empty (null, or an empty string) for true, isn't for false */
                mgmtDomain__empty?: boolean;
                /** @description Filter: family equal to */
                family?: string[];
                /** @description Filter: family not equal to */
                family__n?: string[];
                /** @description Filter: family equal to, ignoring the case */
                family__ie?: string[];
                /** @description Filter: family not equal to, ignoring the case */
                family__nie?: string[];
                /** @description Filter: family contains, ignoring the case */
                family__ic?: string[];
                /** @description Filter: family doesn't contain, ignoring the case */
                family__nic?: string[];
                /** @description Filter: family starts with, ignoring the case */
                family__isw?: string[];
                /** @description Filter: family doesn't start with, ignoring the case */
                family__nisw?: string[];
                /** @description Filter: family ends with, ignoring the case */
                family__iew?: string[];
                /** @description Filter: family doesn't end with, ignoring the case */
                family__niew?: string[];
                /** @description Filter: family matches the (POSIX) regular expression */
                family__regex?: string[];
                /** @description Filter: family matches the (POSIX) regular expression, ignoring the case */
                family__iregex?: string[];
                /** @description Filter: family is empty (null, or an empty string) for true, isn't for false */
                family__empty?: boolean;
                /** @description Filter: driver equal to */
                driver?: string[];
                /** @description Filter: driver not equal to */
                driver__n?: string[];
                /** @description Filter: driver equal to, ignoring the case */
                driver__ie?: string[];
                /** @description Filter: driver not equal to, ignoring the case */
                driver__nie?: string[];
                /** @description Filter: driver contains, ignoring the case */
                driver__ic?: string[];
                /** @description Filter: driver doesn't contain, ignoring the case */
                driver__nic?: string[];
                /** @description Filter: driver starts with, ignoring the case */
                driver__isw?: string[];
                /** @description Filter: driver doesn't start with, ignoring the case */
                driver__nisw?: string[];
                /** @description Filter: driver ends with, ignoring the case */
                driver__iew?: string[];
                /** @description Filter: driver doesn't end with, ignoring the case */
                driver__niew?: string[];
                /** @description Filter: driver matches the (POSIX) regular expression */
                driver__regex?: string[];
                /** @description Filter: driver matches the (POSIX) regular expression, ignoring the case */
                driver__iregex?: string[];
                /** @description Filter: driver is empty (null, or an empty string) for true, isn't for false */
                driver__empty?: boolean;
                /** @description Filter: networkClass equal to */
                networkClass?: ("FIREWALL" | "LOADBALANCER" | "ROUTER" | "SERVER" | "SWITCH" | "SWITCHROUTER" | "ACCESSPOINT" | "WIRELESSCONTROLLER" | "CONSOLESERVER" | "UNKNOWN" | "VOICEGATEWAY")[];
                /** @description Filter: networkClass not equal to */
                networkClass__n?: ("FIREWALL" | "LOADBALANCER" | "ROUTER" | "SERVER" | "SWITCH" | "SWITCHROUTER" | "ACCESSPOINT" | "WIRELESSCONTROLLER" | "CONSOLESERVER" | "UNKNOWN" | "VOICEGATEWAY")[];
                /** @description Filter: networkClass is empty (null, or an empty string) for true, isn't for false */
                networkClass__empty?: boolean;
                /** @description Filter: softwareVersion equal to */
                softwareVersion?: string[];
                /** @description Filter: softwareVersion not equal to */
                softwareVersion__n?: string[];
                /** @description Filter: softwareVersion equal to, ignoring the case */
                softwareVersion__ie?: string[];
                /** @description Filter: softwareVersion not equal to, ignoring the case */
                softwareVersion__nie?: string[];
                /** @description Filter: softwareVersion contains, ignoring the case */
                softwareVersion__ic?: string[];
                /** @description Filter: softwareVersion doesn't contain, ignoring the case */
                softwareVersion__nic?: string[];
                /** @description Filter: softwareVersion starts with, ignoring the case */
                softwareVersion__isw?: string[];
                /** @description Filter: softwareVersion doesn't start with, ignoring the case */
                softwareVersion__nisw?: string[];
                /** @description Filter: softwareVersion ends with, ignoring the case */
                softwareVersion__iew?: string[];
                /** @description Filter: softwareVersion doesn't end with, ignoring the case */
                softwareVersion__niew?: string[];
                /** @description Filter: softwareVersion matches the (POSIX) regular expression */
                softwareVersion__regex?: string[];
                /** @description Filter: softwareVersion matches the (POSIX) regular expression, ignoring the case */
                softwareVersion__iregex?: string[];
                /** @description Filter: softwareVersion is empty (null, or an empty string) for true, isn't for false */
                softwareVersion__empty?: boolean;
                /** @description Filter: softwareLevel equal to */
                softwareLevel?: ("GOLD" | "SILVER" | "BRONZE" | "UNKNOWN")[];
                /** @description Filter: softwareLevel not equal to */
                softwareLevel__n?: ("GOLD" | "SILVER" | "BRONZE" | "UNKNOWN")[];
                /** @description Filter: softwareLevel is empty (null, or an empty string) for true, isn't for false */
                softwareLevel__empty?: boolean;
                /** @description Filter: serialNumber equal to */
                serialNumber?: string[];
                /** @description Filter: serialNumber not equal to */
                serialNumber__n?: string[];
                /** @description Filter: serialNumber equal to, ignoring the case */
                serialNumber__ie?: string[];
                /** @description Filter: serialNumber not equal to, ignoring the case */
                serialNumber__nie?: string[];
                /** @description Filter: serialNumber contains, ignoring the case */
                serialNumber__ic?: string[];
                /** @description Filter: serialNumber doesn't contain, ignoring the case */
                serialNumber__nic?: string[];
                /** @description Filter: serialNumber starts with, ignoring the case */
                serialNumber__isw?: string[];
                /** @description Filter: serialNumber doesn't start with, ignoring the case */
                serialNumber__nisw?: string[];
                /** @description Filter: serialNumber ends with, ignoring the case */
                serialNumber__iew?: string[];
                /** @description Filter: serialNumber doesn't end with, ignoring the case */
                serialNumber__niew?: string[];
                /** @description Filter: serialNumber matches the (POSIX) regular expression */
                serialNumber__regex?: string[];
                /** @description Filter: serialNumber matches the (POSIX) regular expression, ignoring the case */
                serialNumber__iregex?: string[];
                /** @description Filter: serialNumber is empty (null, or an empty string) for true, isn't for false */
                serialNumber__empty?: boolean;
                /** @description Filter: location equal to */
                location?: string[];
                /** @description Filter: location not equal to */
                location__n?: string[];
                /** @description Filter: location equal to, ignoring the case */
                location__ie?: string[];
                /** @description Filter: location not equal to, ignoring the case */
                location__nie?: string[];
                /** @description Filter: location contains, ignoring the case */
                location__ic?: string[];
                /** @description Filter: location doesn't contain, ignoring the case */
                location__nic?: string[];
                /** @description Filter: location starts with, ignoring the case */
                location__isw?: string[];
                /** @description Filter: location doesn't start with, ignoring the case */
                location__nisw?: string[];
                /** @description Filter: location ends with, ignoring the case */
                location__iew?: string[];
                /** @description Filter: location doesn't end with, ignoring the case */
                location__niew?: string[];
                /** @description Filter: location matches the (POSIX) regular expression */
                location__regex?: string[];
                /** @description Filter: location matches the (POSIX) regular expression, ignoring the case */
                location__iregex?: string[];
                /** @description Filter: location is empty (null, or an empty string) for true, isn't for false */
                location__empty?: boolean;
                /** @description Filter: contact equal to */
                contact?: string[];
                /** @description Filter: contact not equal to */
                contact__n?: string[];
                /** @description Filter: contact equal to, ignoring the case */
                contact__ie?: string[];
                /** @description Filter: contact not equal to, ignoring the case */
                contact__nie?: string[];
                /** @description Filter: contact contains, ignoring the case */
                contact__ic?: string[];
                /** @description Filter: contact doesn't contain, ignoring the case */
                contact__nic?: string[];
                /** @description Filter: contact starts with, ignoring the case */
                contact__isw?: string[];
                /** @description Filter: contact doesn't start with, ignoring the case */
                contact__nisw?: string[];
                /** @description Filter: contact ends with, ignoring the case */
                contact__iew?: string[];
                /** @description Filter: contact doesn't end with, ignoring the case */
                contact__niew?: string[];
                /** @description Filter: contact matches the (POSIX) regular expression */
                contact__regex?: string[];
                /** @description Filter: contact matches the (POSIX) regular expression, ignoring the case */
                contact__iregex?: string[];
                /** @description Filter: contact is empty (null, or an empty string) for true, isn't for false */
                contact__empty?: boolean;
                /** @description Filter: comments equal to */
                comments?: string[];
                /** @description Filter: comments not equal to */
                comments__n?: string[];
                /** @description Filter: comments equal to, ignoring the case */
                comments__ie?: string[];
                /** @description Filter: comments not equal to, ignoring the case */
                comments__nie?: string[];
                /** @description Filter: comments contains, ignoring the case */
                comments__ic?: string[];
                /** @description Filter: comments doesn't contain, ignoring the case */
                comments__nic?: string[];
                /** @description Filter: comments starts with, ignoring the case */
                comments__isw?: string[];
                /** @description Filter: comments doesn't start with, ignoring the case */
                comments__nisw?: string[];
                /** @description Filter: comments ends with, ignoring the case */
                comments__iew?: string[];
                /** @description Filter: comments doesn't end with, ignoring the case */
                comments__niew?: string[];
                /** @description Filter: comments matches the (POSIX) regular expression */
                comments__regex?: string[];
                /** @description Filter: comments matches the (POSIX) regular expression, ignoring the case */
                comments__iregex?: string[];
                /** @description Filter: comments is empty (null, or an empty string) for true, isn't for false */
                comments__empty?: boolean;
                /** @description Filter: creator equal to */
                creator?: string[];
                /** @description Filter: creator not equal to */
                creator__n?: string[];
                /** @description Filter: creator equal to, ignoring the case */
                creator__ie?: string[];
                /** @description Filter: creator not equal to, ignoring the case */
                creator__nie?: string[];
                /** @description Filter: creator contains, ignoring the case */
                creator__ic?: string[];
                /** @description Filter: creator doesn't contain, ignoring the case */
                creator__nic?: string[];
                /** @description Filter: creator starts with, ignoring the case */
                creator__isw?: string[];
                /** @description Filter: creator doesn't start with, ignoring the case */
                creator__nisw?: string[];
                /** @description Filter: creator ends with, ignoring the case */
                creator__iew?: string[];
                /** @description Filter: creator doesn't end with, ignoring the case */
                creator__niew?: string[];
                /** @description Filter: creator matches the (POSIX) regular expression */
                creator__regex?: string[];
                /** @description Filter: creator matches the (POSIX) regular expression, ignoring the case */
                creator__iregex?: string[];
                /** @description Filter: creator is empty (null, or an empty string) for true, isn't for false */
                creator__empty?: boolean;
                /** @description Filter: cachedIpAddress equal to */
                cachedIpAddress?: string[];
                /** @description Filter: cachedIpAddress not equal to */
                cachedIpAddress__n?: string[];
                /** @description Filter: cachedIpAddress is empty (null, or an empty string) for true, isn't for false */
                cachedIpAddress__empty?: boolean;
                /** @description Filter: cachedIpAddress IP address within the given subnet (10.0.0.0/8) */
                cachedIpAddress__net?: string[];
                /** @description Filter: creationDate equal to */
                creationDate?: string[];
                /** @description Filter: creationDate not equal to */
                creationDate__n?: string[];
                /** @description Filter: creationDate lower than */
                creationDate__lt?: string;
                /** @description Filter: creationDate lower than or equal to */
                creationDate__lte?: string;
                /** @description Filter: creationDate greater than */
                creationDate__gt?: string;
                /** @description Filter: creationDate greater than or equal to */
                creationDate__gte?: string;
                /** @description Filter: creationDate is empty (null, or an empty string) for true, isn't for false */
                creationDate__empty?: boolean;
                /** @description Filter: changeDate equal to */
                changeDate?: string[];
                /** @description Filter: changeDate not equal to */
                changeDate__n?: string[];
                /** @description Filter: changeDate lower than */
                changeDate__lt?: string;
                /** @description Filter: changeDate lower than or equal to */
                changeDate__lte?: string;
                /** @description Filter: changeDate greater than */
                changeDate__gt?: string;
                /** @description Filter: changeDate greater than or equal to */
                changeDate__gte?: string;
                /** @description Filter: changeDate is empty (null, or an empty string) for true, isn't for false */
                changeDate__empty?: boolean;
                /** @description Filter: eolDate equal to */
                eolDate?: string[];
                /** @description Filter: eolDate not equal to */
                eolDate__n?: string[];
                /** @description Filter: eolDate lower than */
                eolDate__lt?: string;
                /** @description Filter: eolDate lower than or equal to */
                eolDate__lte?: string;
                /** @description Filter: eolDate greater than */
                eolDate__gt?: string;
                /** @description Filter: eolDate greater than or equal to */
                eolDate__gte?: string;
                /** @description Filter: eolDate is empty (null, or an empty string) for true, isn't for false */
                eolDate__empty?: boolean;
                /** @description Filter: eosDate equal to */
                eosDate?: string[];
                /** @description Filter: eosDate not equal to */
                eosDate__n?: string[];
                /** @description Filter: eosDate lower than */
                eosDate__lt?: string;
                /** @description Filter: eosDate lower than or equal to */
                eosDate__lte?: string;
                /** @description Filter: eosDate greater than */
                eosDate__gt?: string;
                /** @description Filter: eosDate greater than or equal to */
                eosDate__gte?: string;
                /** @description Filter: eosDate is empty (null, or an empty string) for true, isn't for false */
                eosDate__empty?: boolean;
                /** @description Filter: lastSnapshotSuccessDate equal to */
                lastSnapshotSuccessDate?: string[];
                /** @description Filter: lastSnapshotSuccessDate not equal to */
                lastSnapshotSuccessDate__n?: string[];
                /** @description Filter: lastSnapshotSuccessDate lower than */
                lastSnapshotSuccessDate__lt?: string;
                /** @description Filter: lastSnapshotSuccessDate lower than or equal to */
                lastSnapshotSuccessDate__lte?: string;
                /** @description Filter: lastSnapshotSuccessDate greater than */
                lastSnapshotSuccessDate__gt?: string;
                /** @description Filter: lastSnapshotSuccessDate greater than or equal to */
                lastSnapshotSuccessDate__gte?: string;
                /** @description Filter: lastSnapshotSuccessDate is empty (null, or an empty string) for true, isn't for false */
                lastSnapshotSuccessDate__empty?: boolean;
                /** @description Filter: lastSnapshotFailureDate equal to */
                lastSnapshotFailureDate?: string[];
                /** @description Filter: lastSnapshotFailureDate not equal to */
                lastSnapshotFailureDate__n?: string[];
                /** @description Filter: lastSnapshotFailureDate lower than */
                lastSnapshotFailureDate__lt?: string;
                /** @description Filter: lastSnapshotFailureDate lower than or equal to */
                lastSnapshotFailureDate__lte?: string;
                /** @description Filter: lastSnapshotFailureDate greater than */
                lastSnapshotFailureDate__gt?: string;
                /** @description Filter: lastSnapshotFailureDate greater than or equal to */
                lastSnapshotFailureDate__gte?: string;
                /** @description Filter: lastSnapshotFailureDate is empty (null, or an empty string) for true, isn't for false */
                lastSnapshotFailureDate__empty?: boolean;
                /** @description Filter: tag equal to */
                tag?: string[];
                /** @description Filter: tag not equal to */
                tag__n?: string[];
                /** @description Filter: tag equal to, ignoring the case */
                tag__ie?: string[];
                /** @description Filter: tag not equal to, ignoring the case */
                tag__nie?: string[];
                /** @description Filter: tag contains, ignoring the case */
                tag__ic?: string[];
                /** @description Filter: tag doesn't contain, ignoring the case */
                tag__nic?: string[];
                /** @description Filter: tag starts with, ignoring the case */
                tag__isw?: string[];
                /** @description Filter: tag doesn't start with, ignoring the case */
                tag__nisw?: string[];
                /** @description Filter: tag is empty (null, or an empty string) for true, isn't for false */
                tag__empty?: boolean;
                /** @description Filter: compliant equal to */
                compliant?: boolean[];
            };
            header?: never;
            path: {
                /** @description Group ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    Link: components["headers"]["Link"];
                    "X-Total-Count": components["headers"]["X-Total-Count"];
                    "Content-Disposition": components["headers"]["Content-Disposition"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ListResponseDevice"];
                    "application/xml": components["schemas"]["ListResponseDevice"];
                    "application/yaml": components["schemas"]["ListResponseDevice"];
                    "text/csv": string;
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": string;
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            404: components["responses"]["NotFound"];
        };
    };
    listHooks: {
        parameters: {
            query?: {
                /** @description Position to continue the list from: the cursor of the next link of the previous page (opaque); only the limit and the selection parameters can change from a page to the next one */
                cursor?: components["parameters"]["Cursor"];
                /** @description Number of items of the page (0: all the items); by default, the page size of the server (100 unless configured otherwise) */
                limit?: components["parameters"]["Limit"];
                /** @description Sort fields, comma-separated, - for a descending order */
                sort?: ("id" | "-id" | "name" | "-name" | "type" | "-type" | "enabled" | "-enabled")[];
                /** @description Free text search; fields: name, targetUrl */
                q?: string;
                /** @description true to count the matching items (in count; not counted by default) */
                count?: components["parameters"]["Count"];
                /** @description View of the items: brief (the declared schema), or full (all the properties of the object) */
                view?: components["parameters"]["ListView"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description Filter: id equal to */
                id?: number[];
                /** @description Filter: id not equal to */
                id__n?: number[];
                /** @description Filter: id lower than */
                id__lt?: number;
                /** @description Filter: id lower than or equal to */
                id__lte?: number;
                /** @description Filter: id greater than */
                id__gt?: number;
                /** @description Filter: id greater than or equal to */
                id__gte?: number;
                /** @description Filter: name equal to */
                name?: string[];
                /** @description Filter: name not equal to */
                name__n?: string[];
                /** @description Filter: name equal to, ignoring the case */
                name__ie?: string[];
                /** @description Filter: name not equal to, ignoring the case */
                name__nie?: string[];
                /** @description Filter: name contains, ignoring the case */
                name__ic?: string[];
                /** @description Filter: name doesn't contain, ignoring the case */
                name__nic?: string[];
                /** @description Filter: name starts with, ignoring the case */
                name__isw?: string[];
                /** @description Filter: name doesn't start with, ignoring the case */
                name__nisw?: string[];
                /** @description Filter: name ends with, ignoring the case */
                name__iew?: string[];
                /** @description Filter: name doesn't end with, ignoring the case */
                name__niew?: string[];
                /** @description Filter: name matches the (POSIX) regular expression */
                name__regex?: string[];
                /** @description Filter: name matches the (POSIX) regular expression, ignoring the case */
                name__iregex?: string[];
                /** @description Filter: name is empty (null, or an empty string) for true, isn't for false */
                name__empty?: boolean;
                /** @description Filter: type equal to */
                type?: "WEB"[];
                /** @description Filter: type not equal to */
                type__n?: "WEB"[];
                /** @description Filter: type is empty (null, or an empty string) for true, isn't for false */
                type__empty?: boolean;
                /** @description Filter: enabled equal to */
                enabled?: boolean[];
                /** @description Filter: targetUrl equal to */
                targetUrl?: string[];
                /** @description Filter: targetUrl not equal to */
                targetUrl__n?: string[];
                /** @description Filter: targetUrl equal to, ignoring the case */
                targetUrl__ie?: string[];
                /** @description Filter: targetUrl not equal to, ignoring the case */
                targetUrl__nie?: string[];
                /** @description Filter: targetUrl contains, ignoring the case */
                targetUrl__ic?: string[];
                /** @description Filter: targetUrl doesn't contain, ignoring the case */
                targetUrl__nic?: string[];
                /** @description Filter: targetUrl starts with, ignoring the case */
                targetUrl__isw?: string[];
                /** @description Filter: targetUrl doesn't start with, ignoring the case */
                targetUrl__nisw?: string[];
                /** @description Filter: targetUrl ends with, ignoring the case */
                targetUrl__iew?: string[];
                /** @description Filter: targetUrl doesn't end with, ignoring the case */
                targetUrl__niew?: string[];
                /** @description Filter: targetUrl matches the (POSIX) regular expression */
                targetUrl__regex?: string[];
                /** @description Filter: targetUrl matches the (POSIX) regular expression, ignoring the case */
                targetUrl__iregex?: string[];
                /** @description Filter: targetUrl is empty (null, or an empty string) for true, isn't for false */
                targetUrl__empty?: boolean;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    Link: components["headers"]["Link"];
                    "X-Total-Count": components["headers"]["X-Total-Count"];
                    "Content-Disposition": components["headers"]["Content-Disposition"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ListResponseHook"];
                    "application/xml": components["schemas"]["ListResponseHook"];
                    "application/yaml": components["schemas"]["ListResponseHook"];
                    "text/csv": string;
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": string;
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
        };
    };
    createHook: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["HookRequest"];
                "application/xml": components["schemas"]["HookRequest"];
                "application/yaml": components["schemas"]["HookRequest"];
            };
        };
        responses: {
            /** @description Created (Location: the new object) */
            201: {
                headers: {
                    Location: components["headers"]["Location"];
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Hook"];
                    "application/xml": components["schemas"]["Hook"];
                    "application/yaml": components["schemas"]["Hook"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            409: components["responses"]["Conflict"];
        };
    };
    getHook: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
            };
            header?: never;
            path: {
                /** @description Hook ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Hook"];
                    "application/xml": components["schemas"]["Hook"];
                    "application/yaml": components["schemas"]["Hook"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
        };
    };
    replaceHook: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
            };
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description Hook ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["HookRequest"];
                "application/xml": components["schemas"]["HookRequest"];
                "application/yaml": components["schemas"]["HookRequest"];
            };
        };
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Hook"];
                    "application/xml": components["schemas"]["Hook"];
                    "application/yaml": components["schemas"]["Hook"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    deleteHook: {
        parameters: {
            query?: never;
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description Hook ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description No content */
            204: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    updateHook: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
            };
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description Hook ID */
                id: number;
            };
            cookie?: never;
        };
        /** @description The properties to change */
        requestBody: {
            content: {
                "application/merge-patch+json": components["schemas"]["HookPatch"];
                "application/json": components["schemas"]["HookPatch"];
                "application/xml": components["schemas"]["HookPatch"];
                "application/yaml": components["schemas"]["HookPatch"];
            };
        };
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Hook"];
                    "application/xml": components["schemas"]["Hook"];
                    "application/yaml": components["schemas"]["Hook"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    listScripts: {
        parameters: {
            query?: {
                /** @description Position to continue the list from: the cursor of the next link of the previous page (opaque); only the limit and the selection parameters can change from a page to the next one */
                cursor?: components["parameters"]["Cursor"];
                /** @description Number of items of the page (0: all the items); by default, the page size of the server (100 unless configured otherwise) */
                limit?: components["parameters"]["Limit"];
                /** @description Sort fields, comma-separated, - for a descending order */
                sort?: ("id" | "-id" | "name" | "-name" | "folder" | "-folder" | "driver" | "-driver" | "creator" | "-creator")[];
                /** @description Free text search; fields: name, folder, creator */
                q?: string;
                /** @description true to count the matching items (in count; not counted by default) */
                count?: components["parameters"]["Count"];
                /** @description View of the items: brief (the declared schema), or full (all the properties of the object) */
                view?: components["parameters"]["ListView"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["ScriptExpand"][];
                /** @description Filter: id equal to */
                id?: number[];
                /** @description Filter: id not equal to */
                id__n?: number[];
                /** @description Filter: id lower than */
                id__lt?: number;
                /** @description Filter: id lower than or equal to */
                id__lte?: number;
                /** @description Filter: id greater than */
                id__gt?: number;
                /** @description Filter: id greater than or equal to */
                id__gte?: number;
                /** @description Filter: name equal to */
                name?: string[];
                /** @description Filter: name not equal to */
                name__n?: string[];
                /** @description Filter: name equal to, ignoring the case */
                name__ie?: string[];
                /** @description Filter: name not equal to, ignoring the case */
                name__nie?: string[];
                /** @description Filter: name contains, ignoring the case */
                name__ic?: string[];
                /** @description Filter: name doesn't contain, ignoring the case */
                name__nic?: string[];
                /** @description Filter: name starts with, ignoring the case */
                name__isw?: string[];
                /** @description Filter: name doesn't start with, ignoring the case */
                name__nisw?: string[];
                /** @description Filter: name ends with, ignoring the case */
                name__iew?: string[];
                /** @description Filter: name doesn't end with, ignoring the case */
                name__niew?: string[];
                /** @description Filter: name matches the (POSIX) regular expression */
                name__regex?: string[];
                /** @description Filter: name matches the (POSIX) regular expression, ignoring the case */
                name__iregex?: string[];
                /** @description Filter: name is empty (null, or an empty string) for true, isn't for false */
                name__empty?: boolean;
                /** @description Filter: folder equal to */
                folder?: string[];
                /** @description Filter: folder not equal to */
                folder__n?: string[];
                /** @description Filter: folder equal to, ignoring the case */
                folder__ie?: string[];
                /** @description Filter: folder not equal to, ignoring the case */
                folder__nie?: string[];
                /** @description Filter: folder contains, ignoring the case */
                folder__ic?: string[];
                /** @description Filter: folder doesn't contain, ignoring the case */
                folder__nic?: string[];
                /** @description Filter: folder starts with, ignoring the case */
                folder__isw?: string[];
                /** @description Filter: folder doesn't start with, ignoring the case */
                folder__nisw?: string[];
                /** @description Filter: folder ends with, ignoring the case */
                folder__iew?: string[];
                /** @description Filter: folder doesn't end with, ignoring the case */
                folder__niew?: string[];
                /** @description Filter: folder matches the (POSIX) regular expression */
                folder__regex?: string[];
                /** @description Filter: folder matches the (POSIX) regular expression, ignoring the case */
                folder__iregex?: string[];
                /** @description Filter: folder is empty (null, or an empty string) for true, isn't for false */
                folder__empty?: boolean;
                /** @description Filter: driver equal to */
                driver?: string[];
                /** @description Filter: driver not equal to */
                driver__n?: string[];
                /** @description Filter: driver equal to, ignoring the case */
                driver__ie?: string[];
                /** @description Filter: driver not equal to, ignoring the case */
                driver__nie?: string[];
                /** @description Filter: driver contains, ignoring the case */
                driver__ic?: string[];
                /** @description Filter: driver doesn't contain, ignoring the case */
                driver__nic?: string[];
                /** @description Filter: driver starts with, ignoring the case */
                driver__isw?: string[];
                /** @description Filter: driver doesn't start with, ignoring the case */
                driver__nisw?: string[];
                /** @description Filter: driver ends with, ignoring the case */
                driver__iew?: string[];
                /** @description Filter: driver doesn't end with, ignoring the case */
                driver__niew?: string[];
                /** @description Filter: driver matches the (POSIX) regular expression */
                driver__regex?: string[];
                /** @description Filter: driver matches the (POSIX) regular expression, ignoring the case */
                driver__iregex?: string[];
                /** @description Filter: driver is empty (null, or an empty string) for true, isn't for false */
                driver__empty?: boolean;
                /** @description Filter: creator equal to */
                creator?: string[];
                /** @description Filter: creator not equal to */
                creator__n?: string[];
                /** @description Filter: creator equal to, ignoring the case */
                creator__ie?: string[];
                /** @description Filter: creator not equal to, ignoring the case */
                creator__nie?: string[];
                /** @description Filter: creator contains, ignoring the case */
                creator__ic?: string[];
                /** @description Filter: creator doesn't contain, ignoring the case */
                creator__nic?: string[];
                /** @description Filter: creator starts with, ignoring the case */
                creator__isw?: string[];
                /** @description Filter: creator doesn't start with, ignoring the case */
                creator__nisw?: string[];
                /** @description Filter: creator ends with, ignoring the case */
                creator__iew?: string[];
                /** @description Filter: creator doesn't end with, ignoring the case */
                creator__niew?: string[];
                /** @description Filter: creator matches the (POSIX) regular expression */
                creator__regex?: string[];
                /** @description Filter: creator matches the (POSIX) regular expression, ignoring the case */
                creator__iregex?: string[];
                /** @description Filter: creator is empty (null, or an empty string) for true, isn't for false */
                creator__empty?: boolean;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    Link: components["headers"]["Link"];
                    "X-Total-Count": components["headers"]["X-Total-Count"];
                    "Content-Disposition": components["headers"]["Content-Disposition"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ListResponseScript"];
                    "application/xml": components["schemas"]["ListResponseScript"];
                    "application/yaml": components["schemas"]["ListResponseScript"];
                    "text/csv": string;
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": string;
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
        };
    };
    createScript: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["ScriptExpand"][];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["ScriptRequest"];
                "application/xml": components["schemas"]["ScriptRequest"];
                "application/yaml": components["schemas"]["ScriptRequest"];
            };
        };
        responses: {
            /** @description Created (Location: the new object) */
            201: {
                headers: {
                    Location: components["headers"]["Location"];
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Script"];
                    "application/xml": components["schemas"]["Script"];
                    "application/yaml": components["schemas"]["Script"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            409: components["responses"]["Conflict"];
        };
    };
    getScript: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["ScriptExpand"][];
            };
            header?: never;
            path: {
                /** @description Script ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Script"];
                    "application/xml": components["schemas"]["Script"];
                    "application/yaml": components["schemas"]["Script"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
        };
    };
    replaceScript: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["ScriptExpand"][];
            };
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description Script ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["ScriptRequest"];
                "application/xml": components["schemas"]["ScriptRequest"];
                "application/yaml": components["schemas"]["ScriptRequest"];
            };
        };
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Script"];
                    "application/xml": components["schemas"]["Script"];
                    "application/yaml": components["schemas"]["Script"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    deleteScript: {
        parameters: {
            query?: never;
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description Script ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description No content */
            204: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    updateScript: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["ScriptExpand"][];
            };
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description Script ID */
                id: number;
            };
            cookie?: never;
        };
        /** @description The properties to change */
        requestBody: {
            content: {
                "application/merge-patch+json": components["schemas"]["ScriptPatch"];
                "application/json": components["schemas"]["ScriptPatch"];
                "application/xml": components["schemas"]["ScriptPatch"];
                "application/yaml": components["schemas"]["ScriptPatch"];
            };
        };
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Script"];
                    "application/xml": components["schemas"]["Script"];
                    "application/yaml": components["schemas"]["Script"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    validateScript: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["ScriptExpand"][];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["ScriptRequest"];
                "application/xml": components["schemas"]["ScriptRequest"];
                "application/yaml": components["schemas"]["ScriptRequest"];
            };
        };
        responses: {
            /** @description OK */
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Script"];
                    "application/xml": components["schemas"]["Script"];
                    "application/yaml": components["schemas"]["Script"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            409: components["responses"]["Conflict"];
        };
    };
    getHealth: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Health"];
                    "application/xml": components["schemas"]["Health"];
                    "application/yaml": components["schemas"]["Health"];
                };
            };
            400: components["responses"]["BadRequest"];
            /** @description Unavailable */
            503: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Health"];
                    "application/xml": components["schemas"]["Health"];
                    "application/yaml": components["schemas"]["Health"];
                };
            };
        };
    };
    getClusterMaster: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ClusterMaster"];
                    "application/xml": components["schemas"]["ClusterMaster"];
                    "application/yaml": components["schemas"]["ClusterMaster"];
                };
            };
            400: components["responses"]["BadRequest"];
            /** @description Unavailable */
            503: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ClusterMaster"];
                    "application/xml": components["schemas"]["ClusterMaster"];
                    "application/yaml": components["schemas"]["ClusterMaster"];
                };
            };
        };
    };
    getSystemInfo: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["SystemInfo"];
                    "application/xml": components["schemas"]["SystemInfo"];
                    "application/yaml": components["schemas"]["SystemInfo"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
        };
    };
    listClusterMembers: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    "X-Total-Count": components["headers"]["X-Total-Count"];
                    "Content-Disposition": components["headers"]["Content-Disposition"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ListResponseClusterMember"];
                    "application/xml": components["schemas"]["ListResponseClusterMember"];
                    "application/yaml": components["schemas"]["ListResponseClusterMember"];
                    "text/csv": string;
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": string;
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
        };
    };
    listServices: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    "X-Total-Count": components["headers"]["X-Total-Count"];
                    "Content-Disposition": components["headers"]["Content-Disposition"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ListResponseService"];
                    "application/xml": components["schemas"]["ListResponseService"];
                    "application/yaml": components["schemas"]["ListResponseService"];
                    "text/csv": string;
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": string;
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
        };
    };
    listDeviceTasks: {
        parameters: {
            query?: {
                /** @description Position to continue the list from: the cursor of the next link of the previous page (opaque); only the limit and the selection parameters can change from a page to the next one */
                cursor?: components["parameters"]["Cursor"];
                /** @description Number of items of the page (0: all the items); by default, the page size of the server (100 unless configured otherwise) */
                limit?: components["parameters"]["Limit"];
                /** @description Sort fields, comma-separated, - for a descending order */
                sort?: ("id" | "-id" | "type" | "-type" | "status" | "-status" | "creator" | "-creator" | "target" | "-target" | "priority" | "-priority" | "scheduleType" | "-scheduleType" | "scheduleReference" | "-scheduleReference" | "creationDate" | "-creationDate" | "changeDate" | "-changeDate" | "executionDate" | "-executionDate" | "date" | "-date" | "activity" | "-activity" | "childOrder" | "-childOrder")[];
                /** @description Free text search; fields: creator, target, comments */
                q?: string;
                /** @description true to count the matching items (in count; not counted by default) */
                count?: components["parameters"]["Count"];
                /** @description View of the items: brief (the declared schema), or full (all the properties of the object) */
                view?: components["parameters"]["ListView"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["TaskExpand"][];
                /** @description Filter: id equal to */
                id?: number[];
                /** @description Filter: id not equal to */
                id__n?: number[];
                /** @description Filter: id lower than */
                id__lt?: number;
                /** @description Filter: id lower than or equal to */
                id__lte?: number;
                /** @description Filter: id greater than */
                id__gt?: number;
                /** @description Filter: id greater than or equal to */
                id__gte?: number;
                /** @description Filter: type equal to */
                type?: ("TAKE_SNAPSHOT" | "RUN_DIAGNOSTICS" | "CHECK_COMPLIANCE" | "RUN_DEVICE_SCRIPT" | "DISCOVER_DEVICE_TYPE" | "SCAN_SUBNETS" | "PURGE_DATABASE" | "TAKE_GROUP_SNAPSHOT" | "CHECK_GROUP_COMPLIANCE" | "CHECK_GROUP_SOFTWARE" | "RUN_GROUP_DIAGNOSTICS" | "RUN_DEVICE_GROUP_SCRIPT")[];
                /** @description Filter: type not equal to */
                type__n?: ("TAKE_SNAPSHOT" | "RUN_DIAGNOSTICS" | "CHECK_COMPLIANCE" | "RUN_DEVICE_SCRIPT" | "DISCOVER_DEVICE_TYPE" | "SCAN_SUBNETS" | "PURGE_DATABASE" | "TAKE_GROUP_SNAPSHOT" | "CHECK_GROUP_COMPLIANCE" | "CHECK_GROUP_SOFTWARE" | "RUN_GROUP_DIAGNOSTICS" | "RUN_DEVICE_GROUP_SCRIPT")[];
                /** @description Filter: type is empty (null, or an empty string) for true, isn't for false */
                type__empty?: boolean;
                /** @description Filter: status equal to */
                status?: ("CANCELLED" | "FAILURE" | "NEW" | "RUNNING" | "SCHEDULED" | "SUCCESS" | "WAITING" | "DELAYED")[];
                /** @description Filter: status not equal to */
                status__n?: ("CANCELLED" | "FAILURE" | "NEW" | "RUNNING" | "SCHEDULED" | "SUCCESS" | "WAITING" | "DELAYED")[];
                /** @description Filter: status is empty (null, or an empty string) for true, isn't for false */
                status__empty?: boolean;
                /** @description Filter: creator equal to */
                creator?: string[];
                /** @description Filter: creator not equal to */
                creator__n?: string[];
                /** @description Filter: creator equal to, ignoring the case */
                creator__ie?: string[];
                /** @description Filter: creator not equal to, ignoring the case */
                creator__nie?: string[];
                /** @description Filter: creator contains, ignoring the case */
                creator__ic?: string[];
                /** @description Filter: creator doesn't contain, ignoring the case */
                creator__nic?: string[];
                /** @description Filter: creator starts with, ignoring the case */
                creator__isw?: string[];
                /** @description Filter: creator doesn't start with, ignoring the case */
                creator__nisw?: string[];
                /** @description Filter: creator ends with, ignoring the case */
                creator__iew?: string[];
                /** @description Filter: creator doesn't end with, ignoring the case */
                creator__niew?: string[];
                /** @description Filter: creator matches the (POSIX) regular expression */
                creator__regex?: string[];
                /** @description Filter: creator matches the (POSIX) regular expression, ignoring the case */
                creator__iregex?: string[];
                /** @description Filter: creator is empty (null, or an empty string) for true, isn't for false */
                creator__empty?: boolean;
                /** @description Filter: target equal to */
                target?: string[];
                /** @description Filter: target not equal to */
                target__n?: string[];
                /** @description Filter: target equal to, ignoring the case */
                target__ie?: string[];
                /** @description Filter: target not equal to, ignoring the case */
                target__nie?: string[];
                /** @description Filter: target contains, ignoring the case */
                target__ic?: string[];
                /** @description Filter: target doesn't contain, ignoring the case */
                target__nic?: string[];
                /** @description Filter: target starts with, ignoring the case */
                target__isw?: string[];
                /** @description Filter: target doesn't start with, ignoring the case */
                target__nisw?: string[];
                /** @description Filter: target ends with, ignoring the case */
                target__iew?: string[];
                /** @description Filter: target doesn't end with, ignoring the case */
                target__niew?: string[];
                /** @description Filter: target matches the (POSIX) regular expression */
                target__regex?: string[];
                /** @description Filter: target matches the (POSIX) regular expression, ignoring the case */
                target__iregex?: string[];
                /** @description Filter: target is empty (null, or an empty string) for true, isn't for false */
                target__empty?: boolean;
                /** @description Filter: comments equal to */
                comments?: string[];
                /** @description Filter: comments not equal to */
                comments__n?: string[];
                /** @description Filter: comments equal to, ignoring the case */
                comments__ie?: string[];
                /** @description Filter: comments not equal to, ignoring the case */
                comments__nie?: string[];
                /** @description Filter: comments contains, ignoring the case */
                comments__ic?: string[];
                /** @description Filter: comments doesn't contain, ignoring the case */
                comments__nic?: string[];
                /** @description Filter: comments starts with, ignoring the case */
                comments__isw?: string[];
                /** @description Filter: comments doesn't start with, ignoring the case */
                comments__nisw?: string[];
                /** @description Filter: comments ends with, ignoring the case */
                comments__iew?: string[];
                /** @description Filter: comments doesn't end with, ignoring the case */
                comments__niew?: string[];
                /** @description Filter: comments matches the (POSIX) regular expression */
                comments__regex?: string[];
                /** @description Filter: comments matches the (POSIX) regular expression, ignoring the case */
                comments__iregex?: string[];
                /** @description Filter: comments is empty (null, or an empty string) for true, isn't for false */
                comments__empty?: boolean;
                /** @description Filter: priority equal to */
                priority?: number[];
                /** @description Filter: priority not equal to */
                priority__n?: number[];
                /** @description Filter: priority lower than */
                priority__lt?: number;
                /** @description Filter: priority lower than or equal to */
                priority__lte?: number;
                /** @description Filter: priority greater than */
                priority__gt?: number;
                /** @description Filter: priority greater than or equal to */
                priority__gte?: number;
                /** @description Filter: priority is empty (null, or an empty string) for true, isn't for false */
                priority__empty?: boolean;
                /** @description Filter: scheduleType equal to */
                scheduleType?: ("ASAP" | "AT" | "DAILY" | "MONTHLY" | "WEEKLY" | "HOURLY")[];
                /** @description Filter: scheduleType not equal to */
                scheduleType__n?: ("ASAP" | "AT" | "DAILY" | "MONTHLY" | "WEEKLY" | "HOURLY")[];
                /** @description Filter: scheduleType is empty (null, or an empty string) for true, isn't for false */
                scheduleType__empty?: boolean;
                /** @description Filter: scheduleReference equal to */
                scheduleReference?: string[];
                /** @description Filter: scheduleReference not equal to */
                scheduleReference__n?: string[];
                /** @description Filter: scheduleReference lower than */
                scheduleReference__lt?: string;
                /** @description Filter: scheduleReference lower than or equal to */
                scheduleReference__lte?: string;
                /** @description Filter: scheduleReference greater than */
                scheduleReference__gt?: string;
                /** @description Filter: scheduleReference greater than or equal to */
                scheduleReference__gte?: string;
                /** @description Filter: scheduleReference is empty (null, or an empty string) for true, isn't for false */
                scheduleReference__empty?: boolean;
                /** @description Filter: creationDate equal to */
                creationDate?: string[];
                /** @description Filter: creationDate not equal to */
                creationDate__n?: string[];
                /** @description Filter: creationDate lower than */
                creationDate__lt?: string;
                /** @description Filter: creationDate lower than or equal to */
                creationDate__lte?: string;
                /** @description Filter: creationDate greater than */
                creationDate__gt?: string;
                /** @description Filter: creationDate greater than or equal to */
                creationDate__gte?: string;
                /** @description Filter: creationDate is empty (null, or an empty string) for true, isn't for false */
                creationDate__empty?: boolean;
                /** @description Filter: changeDate equal to */
                changeDate?: string[];
                /** @description Filter: changeDate not equal to */
                changeDate__n?: string[];
                /** @description Filter: changeDate lower than */
                changeDate__lt?: string;
                /** @description Filter: changeDate lower than or equal to */
                changeDate__lte?: string;
                /** @description Filter: changeDate greater than */
                changeDate__gt?: string;
                /** @description Filter: changeDate greater than or equal to */
                changeDate__gte?: string;
                /** @description Filter: changeDate is empty (null, or an empty string) for true, isn't for false */
                changeDate__empty?: boolean;
                /** @description Filter: executionDate equal to */
                executionDate?: string[];
                /** @description Filter: executionDate not equal to */
                executionDate__n?: string[];
                /** @description Filter: executionDate lower than */
                executionDate__lt?: string;
                /** @description Filter: executionDate lower than or equal to */
                executionDate__lte?: string;
                /** @description Filter: executionDate greater than */
                executionDate__gt?: string;
                /** @description Filter: executionDate greater than or equal to */
                executionDate__gte?: string;
                /** @description Filter: executionDate is empty (null, or an empty string) for true, isn't for false */
                executionDate__empty?: boolean;
                /** @description Filter: date equal to */
                date?: string[];
                /** @description Filter: date not equal to */
                date__n?: string[];
                /** @description Filter: date lower than */
                date__lt?: string;
                /** @description Filter: date lower than or equal to */
                date__lte?: string;
                /** @description Filter: date greater than */
                date__gt?: string;
                /** @description Filter: date greater than or equal to */
                date__gte?: string;
                /** @description Filter: date is empty (null, or an empty string) for true, isn't for false */
                date__empty?: boolean;
                /** @description Filter: activity equal to */
                activity?: number[];
                /** @description Filter: activity not equal to */
                activity__n?: number[];
                /** @description Filter: activity lower than */
                activity__lt?: number;
                /** @description Filter: activity lower than or equal to */
                activity__lte?: number;
                /** @description Filter: activity greater than */
                activity__gt?: number;
                /** @description Filter: activity greater than or equal to */
                activity__gte?: number;
                /** @description Filter: activity is empty (null, or an empty string) for true, isn't for false */
                activity__empty?: boolean;
                /** @description Filter: group equal to */
                group?: number[];
                /** @description Filter: group not equal to */
                group__n?: number[];
                /** @description Filter: group is empty (null, or an empty string) for true, isn't for false */
                group__empty?: boolean;
                /** @description Filter: parentTask equal to */
                parentTask?: number[];
                /** @description Filter: parentTask not equal to */
                parentTask__n?: number[];
                /** @description Filter: parentTask is empty (null, or an empty string) for true, isn't for false */
                parentTask__empty?: boolean;
                /** @description Filter: childOrder equal to */
                childOrder?: number[];
                /** @description Filter: childOrder not equal to */
                childOrder__n?: number[];
                /** @description Filter: childOrder lower than */
                childOrder__lt?: number;
                /** @description Filter: childOrder lower than or equal to */
                childOrder__lte?: number;
                /** @description Filter: childOrder greater than */
                childOrder__gt?: number;
                /** @description Filter: childOrder greater than or equal to */
                childOrder__gte?: number;
                /** @description Filter: childOrder is empty (null, or an empty string) for true, isn't for false */
                childOrder__empty?: boolean;
                /** @description Filter: runnerId equal to */
                runnerId?: string[];
                /** @description Filter: runnerId not equal to */
                runnerId__n?: string[];
                /** @description Filter: runnerId equal to, ignoring the case */
                runnerId__ie?: string[];
                /** @description Filter: runnerId not equal to, ignoring the case */
                runnerId__nie?: string[];
                /** @description Filter: runnerId contains, ignoring the case */
                runnerId__ic?: string[];
                /** @description Filter: runnerId doesn't contain, ignoring the case */
                runnerId__nic?: string[];
                /** @description Filter: runnerId starts with, ignoring the case */
                runnerId__isw?: string[];
                /** @description Filter: runnerId doesn't start with, ignoring the case */
                runnerId__nisw?: string[];
                /** @description Filter: runnerId ends with, ignoring the case */
                runnerId__iew?: string[];
                /** @description Filter: runnerId doesn't end with, ignoring the case */
                runnerId__niew?: string[];
                /** @description Filter: runnerId matches the (POSIX) regular expression */
                runnerId__regex?: string[];
                /** @description Filter: runnerId matches the (POSIX) regular expression, ignoring the case */
                runnerId__iregex?: string[];
                /** @description Filter: runnerId is empty (null, or an empty string) for true, isn't for false */
                runnerId__empty?: boolean;
                /** @description Filter: debugEnabled equal to */
                debugEnabled?: boolean[];
            };
            header?: never;
            path: {
                /** @description Device ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    Link: components["headers"]["Link"];
                    "X-Total-Count": components["headers"]["X-Total-Count"];
                    "Content-Disposition": components["headers"]["Content-Disposition"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ListResponseTask"];
                    "application/xml": components["schemas"]["ListResponseTask"];
                    "application/yaml": components["schemas"]["ListResponseTask"];
                    "text/csv": string;
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": string;
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            404: components["responses"]["NotFound"];
        };
    };
    cancelTask: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["TaskExpand"][];
            };
            header?: never;
            path: {
                /** @description Task ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Task"];
                    "application/xml": components["schemas"]["Task"];
                    "application/yaml": components["schemas"]["Task"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
        };
    };
    listTasks: {
        parameters: {
            query?: {
                /** @description Position to continue the list from: the cursor of the next link of the previous page (opaque); only the limit and the selection parameters can change from a page to the next one */
                cursor?: components["parameters"]["Cursor"];
                /** @description Number of items of the page (0: all the items); by default, the page size of the server (100 unless configured otherwise) */
                limit?: components["parameters"]["Limit"];
                /** @description Sort fields, comma-separated, - for a descending order */
                sort?: ("id" | "-id" | "type" | "-type" | "status" | "-status" | "creator" | "-creator" | "target" | "-target" | "priority" | "-priority" | "scheduleType" | "-scheduleType" | "scheduleReference" | "-scheduleReference" | "creationDate" | "-creationDate" | "changeDate" | "-changeDate" | "executionDate" | "-executionDate" | "date" | "-date" | "activity" | "-activity" | "childOrder" | "-childOrder")[];
                /** @description Free text search; fields: creator, target, comments */
                q?: string;
                /** @description true to count the matching items (in count; not counted by default) */
                count?: components["parameters"]["Count"];
                /** @description View of the items: brief (the declared schema), or full (all the properties of the object) */
                view?: components["parameters"]["ListView"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["TaskExpand"][];
                /** @description Filter: id equal to */
                id?: number[];
                /** @description Filter: id not equal to */
                id__n?: number[];
                /** @description Filter: id lower than */
                id__lt?: number;
                /** @description Filter: id lower than or equal to */
                id__lte?: number;
                /** @description Filter: id greater than */
                id__gt?: number;
                /** @description Filter: id greater than or equal to */
                id__gte?: number;
                /** @description Filter: type equal to */
                type?: ("TAKE_SNAPSHOT" | "RUN_DIAGNOSTICS" | "CHECK_COMPLIANCE" | "RUN_DEVICE_SCRIPT" | "DISCOVER_DEVICE_TYPE" | "SCAN_SUBNETS" | "PURGE_DATABASE" | "TAKE_GROUP_SNAPSHOT" | "CHECK_GROUP_COMPLIANCE" | "CHECK_GROUP_SOFTWARE" | "RUN_GROUP_DIAGNOSTICS" | "RUN_DEVICE_GROUP_SCRIPT")[];
                /** @description Filter: type not equal to */
                type__n?: ("TAKE_SNAPSHOT" | "RUN_DIAGNOSTICS" | "CHECK_COMPLIANCE" | "RUN_DEVICE_SCRIPT" | "DISCOVER_DEVICE_TYPE" | "SCAN_SUBNETS" | "PURGE_DATABASE" | "TAKE_GROUP_SNAPSHOT" | "CHECK_GROUP_COMPLIANCE" | "CHECK_GROUP_SOFTWARE" | "RUN_GROUP_DIAGNOSTICS" | "RUN_DEVICE_GROUP_SCRIPT")[];
                /** @description Filter: type is empty (null, or an empty string) for true, isn't for false */
                type__empty?: boolean;
                /** @description Filter: status equal to */
                status?: ("CANCELLED" | "FAILURE" | "NEW" | "RUNNING" | "SCHEDULED" | "SUCCESS" | "WAITING" | "DELAYED")[];
                /** @description Filter: status not equal to */
                status__n?: ("CANCELLED" | "FAILURE" | "NEW" | "RUNNING" | "SCHEDULED" | "SUCCESS" | "WAITING" | "DELAYED")[];
                /** @description Filter: status is empty (null, or an empty string) for true, isn't for false */
                status__empty?: boolean;
                /** @description Filter: creator equal to */
                creator?: string[];
                /** @description Filter: creator not equal to */
                creator__n?: string[];
                /** @description Filter: creator equal to, ignoring the case */
                creator__ie?: string[];
                /** @description Filter: creator not equal to, ignoring the case */
                creator__nie?: string[];
                /** @description Filter: creator contains, ignoring the case */
                creator__ic?: string[];
                /** @description Filter: creator doesn't contain, ignoring the case */
                creator__nic?: string[];
                /** @description Filter: creator starts with, ignoring the case */
                creator__isw?: string[];
                /** @description Filter: creator doesn't start with, ignoring the case */
                creator__nisw?: string[];
                /** @description Filter: creator ends with, ignoring the case */
                creator__iew?: string[];
                /** @description Filter: creator doesn't end with, ignoring the case */
                creator__niew?: string[];
                /** @description Filter: creator matches the (POSIX) regular expression */
                creator__regex?: string[];
                /** @description Filter: creator matches the (POSIX) regular expression, ignoring the case */
                creator__iregex?: string[];
                /** @description Filter: creator is empty (null, or an empty string) for true, isn't for false */
                creator__empty?: boolean;
                /** @description Filter: target equal to */
                target?: string[];
                /** @description Filter: target not equal to */
                target__n?: string[];
                /** @description Filter: target equal to, ignoring the case */
                target__ie?: string[];
                /** @description Filter: target not equal to, ignoring the case */
                target__nie?: string[];
                /** @description Filter: target contains, ignoring the case */
                target__ic?: string[];
                /** @description Filter: target doesn't contain, ignoring the case */
                target__nic?: string[];
                /** @description Filter: target starts with, ignoring the case */
                target__isw?: string[];
                /** @description Filter: target doesn't start with, ignoring the case */
                target__nisw?: string[];
                /** @description Filter: target ends with, ignoring the case */
                target__iew?: string[];
                /** @description Filter: target doesn't end with, ignoring the case */
                target__niew?: string[];
                /** @description Filter: target matches the (POSIX) regular expression */
                target__regex?: string[];
                /** @description Filter: target matches the (POSIX) regular expression, ignoring the case */
                target__iregex?: string[];
                /** @description Filter: target is empty (null, or an empty string) for true, isn't for false */
                target__empty?: boolean;
                /** @description Filter: comments equal to */
                comments?: string[];
                /** @description Filter: comments not equal to */
                comments__n?: string[];
                /** @description Filter: comments equal to, ignoring the case */
                comments__ie?: string[];
                /** @description Filter: comments not equal to, ignoring the case */
                comments__nie?: string[];
                /** @description Filter: comments contains, ignoring the case */
                comments__ic?: string[];
                /** @description Filter: comments doesn't contain, ignoring the case */
                comments__nic?: string[];
                /** @description Filter: comments starts with, ignoring the case */
                comments__isw?: string[];
                /** @description Filter: comments doesn't start with, ignoring the case */
                comments__nisw?: string[];
                /** @description Filter: comments ends with, ignoring the case */
                comments__iew?: string[];
                /** @description Filter: comments doesn't end with, ignoring the case */
                comments__niew?: string[];
                /** @description Filter: comments matches the (POSIX) regular expression */
                comments__regex?: string[];
                /** @description Filter: comments matches the (POSIX) regular expression, ignoring the case */
                comments__iregex?: string[];
                /** @description Filter: comments is empty (null, or an empty string) for true, isn't for false */
                comments__empty?: boolean;
                /** @description Filter: priority equal to */
                priority?: number[];
                /** @description Filter: priority not equal to */
                priority__n?: number[];
                /** @description Filter: priority lower than */
                priority__lt?: number;
                /** @description Filter: priority lower than or equal to */
                priority__lte?: number;
                /** @description Filter: priority greater than */
                priority__gt?: number;
                /** @description Filter: priority greater than or equal to */
                priority__gte?: number;
                /** @description Filter: priority is empty (null, or an empty string) for true, isn't for false */
                priority__empty?: boolean;
                /** @description Filter: scheduleType equal to */
                scheduleType?: ("ASAP" | "AT" | "DAILY" | "MONTHLY" | "WEEKLY" | "HOURLY")[];
                /** @description Filter: scheduleType not equal to */
                scheduleType__n?: ("ASAP" | "AT" | "DAILY" | "MONTHLY" | "WEEKLY" | "HOURLY")[];
                /** @description Filter: scheduleType is empty (null, or an empty string) for true, isn't for false */
                scheduleType__empty?: boolean;
                /** @description Filter: scheduleReference equal to */
                scheduleReference?: string[];
                /** @description Filter: scheduleReference not equal to */
                scheduleReference__n?: string[];
                /** @description Filter: scheduleReference lower than */
                scheduleReference__lt?: string;
                /** @description Filter: scheduleReference lower than or equal to */
                scheduleReference__lte?: string;
                /** @description Filter: scheduleReference greater than */
                scheduleReference__gt?: string;
                /** @description Filter: scheduleReference greater than or equal to */
                scheduleReference__gte?: string;
                /** @description Filter: scheduleReference is empty (null, or an empty string) for true, isn't for false */
                scheduleReference__empty?: boolean;
                /** @description Filter: creationDate equal to */
                creationDate?: string[];
                /** @description Filter: creationDate not equal to */
                creationDate__n?: string[];
                /** @description Filter: creationDate lower than */
                creationDate__lt?: string;
                /** @description Filter: creationDate lower than or equal to */
                creationDate__lte?: string;
                /** @description Filter: creationDate greater than */
                creationDate__gt?: string;
                /** @description Filter: creationDate greater than or equal to */
                creationDate__gte?: string;
                /** @description Filter: creationDate is empty (null, or an empty string) for true, isn't for false */
                creationDate__empty?: boolean;
                /** @description Filter: changeDate equal to */
                changeDate?: string[];
                /** @description Filter: changeDate not equal to */
                changeDate__n?: string[];
                /** @description Filter: changeDate lower than */
                changeDate__lt?: string;
                /** @description Filter: changeDate lower than or equal to */
                changeDate__lte?: string;
                /** @description Filter: changeDate greater than */
                changeDate__gt?: string;
                /** @description Filter: changeDate greater than or equal to */
                changeDate__gte?: string;
                /** @description Filter: changeDate is empty (null, or an empty string) for true, isn't for false */
                changeDate__empty?: boolean;
                /** @description Filter: executionDate equal to */
                executionDate?: string[];
                /** @description Filter: executionDate not equal to */
                executionDate__n?: string[];
                /** @description Filter: executionDate lower than */
                executionDate__lt?: string;
                /** @description Filter: executionDate lower than or equal to */
                executionDate__lte?: string;
                /** @description Filter: executionDate greater than */
                executionDate__gt?: string;
                /** @description Filter: executionDate greater than or equal to */
                executionDate__gte?: string;
                /** @description Filter: executionDate is empty (null, or an empty string) for true, isn't for false */
                executionDate__empty?: boolean;
                /** @description Filter: date equal to */
                date?: string[];
                /** @description Filter: date not equal to */
                date__n?: string[];
                /** @description Filter: date lower than */
                date__lt?: string;
                /** @description Filter: date lower than or equal to */
                date__lte?: string;
                /** @description Filter: date greater than */
                date__gt?: string;
                /** @description Filter: date greater than or equal to */
                date__gte?: string;
                /** @description Filter: date is empty (null, or an empty string) for true, isn't for false */
                date__empty?: boolean;
                /** @description Filter: activity equal to */
                activity?: number[];
                /** @description Filter: activity not equal to */
                activity__n?: number[];
                /** @description Filter: activity lower than */
                activity__lt?: number;
                /** @description Filter: activity lower than or equal to */
                activity__lte?: number;
                /** @description Filter: activity greater than */
                activity__gt?: number;
                /** @description Filter: activity greater than or equal to */
                activity__gte?: number;
                /** @description Filter: activity is empty (null, or an empty string) for true, isn't for false */
                activity__empty?: boolean;
                /** @description Filter: device equal to */
                device?: number[];
                /** @description Filter: device not equal to */
                device__n?: number[];
                /** @description Filter: device is empty (null, or an empty string) for true, isn't for false */
                device__empty?: boolean;
                /** @description Filter: group equal to */
                group?: number[];
                /** @description Filter: group not equal to */
                group__n?: number[];
                /** @description Filter: group is empty (null, or an empty string) for true, isn't for false */
                group__empty?: boolean;
                /** @description Filter: parentTask equal to */
                parentTask?: number[];
                /** @description Filter: parentTask not equal to */
                parentTask__n?: number[];
                /** @description Filter: parentTask is empty (null, or an empty string) for true, isn't for false */
                parentTask__empty?: boolean;
                /** @description Filter: childOrder equal to */
                childOrder?: number[];
                /** @description Filter: childOrder not equal to */
                childOrder__n?: number[];
                /** @description Filter: childOrder lower than */
                childOrder__lt?: number;
                /** @description Filter: childOrder lower than or equal to */
                childOrder__lte?: number;
                /** @description Filter: childOrder greater than */
                childOrder__gt?: number;
                /** @description Filter: childOrder greater than or equal to */
                childOrder__gte?: number;
                /** @description Filter: childOrder is empty (null, or an empty string) for true, isn't for false */
                childOrder__empty?: boolean;
                /** @description Filter: runnerId equal to */
                runnerId?: string[];
                /** @description Filter: runnerId not equal to */
                runnerId__n?: string[];
                /** @description Filter: runnerId equal to, ignoring the case */
                runnerId__ie?: string[];
                /** @description Filter: runnerId not equal to, ignoring the case */
                runnerId__nie?: string[];
                /** @description Filter: runnerId contains, ignoring the case */
                runnerId__ic?: string[];
                /** @description Filter: runnerId doesn't contain, ignoring the case */
                runnerId__nic?: string[];
                /** @description Filter: runnerId starts with, ignoring the case */
                runnerId__isw?: string[];
                /** @description Filter: runnerId doesn't start with, ignoring the case */
                runnerId__nisw?: string[];
                /** @description Filter: runnerId ends with, ignoring the case */
                runnerId__iew?: string[];
                /** @description Filter: runnerId doesn't end with, ignoring the case */
                runnerId__niew?: string[];
                /** @description Filter: runnerId matches the (POSIX) regular expression */
                runnerId__regex?: string[];
                /** @description Filter: runnerId matches the (POSIX) regular expression, ignoring the case */
                runnerId__iregex?: string[];
                /** @description Filter: runnerId is empty (null, or an empty string) for true, isn't for false */
                runnerId__empty?: boolean;
                /** @description Filter: debugEnabled equal to */
                debugEnabled?: boolean[];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    Link: components["headers"]["Link"];
                    "X-Total-Count": components["headers"]["X-Total-Count"];
                    "Content-Disposition": components["headers"]["Content-Disposition"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ListResponseTask"];
                    "application/xml": components["schemas"]["ListResponseTask"];
                    "application/yaml": components["schemas"]["ListResponseTask"];
                    "text/csv": string;
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": string;
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
        };
    };
    createTask: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["TaskExpand"][];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["TaskRequest"];
                "application/xml": components["schemas"]["TaskRequest"];
                "application/yaml": components["schemas"]["TaskRequest"];
            };
        };
        responses: {
            /** @description Accepted (Location: the task doing the work) */
            202: {
                headers: {
                    Location: components["headers"]["Location"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Task"];
                    "application/xml": components["schemas"]["Task"];
                    "application/yaml": components["schemas"]["Task"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            409: components["responses"]["Conflict"];
        };
    };
    getTask: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description References to write in their full view (written even when the view or the fields don't include them), comma-separated */
                expand?: components["schemas"]["TaskExpand"][];
            };
            header?: never;
            path: {
                /** @description Task ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Task"];
                    "application/xml": components["schemas"]["Task"];
                    "application/yaml": components["schemas"]["Task"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            404: components["responses"]["NotFound"];
        };
    };
    getTaskDebugLog: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                /** @description Task ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "text/plain": string;
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
        };
    };
    getTaskStats: {
        parameters: {
            query?: {
                /** @description Free text search (as in the list) */
                q?: string;
                /** @description Fields to count by (up to two), comma-separated */
                groupBy?: ("type" | "status" | "creator" | "scheduleType" | "device" | "group" | "runnerId")[];
                /** @description Size of the time buckets */
                interval?: components["parameters"]["StatsInterval"];
                /** @description Date field of the time buckets */
                on?: "scheduleReference" | "creationDate" | "changeDate" | "executionDate" | "date";
                /** @description Start of the range (included) */
                from?: components["parameters"]["StatsFrom"];
                /** @description End of the range (excluded) */
                to?: components["parameters"]["StatsTo"];
                /** @description Time zone of the buckets (IANA name, UTC by default) */
                timeZone?: components["parameters"]["StatsTimeZone"];
                /** @description Filter: id equal to */
                id?: number[];
                /** @description Filter: id not equal to */
                id__n?: number[];
                /** @description Filter: id lower than */
                id__lt?: number;
                /** @description Filter: id lower than or equal to */
                id__lte?: number;
                /** @description Filter: id greater than */
                id__gt?: number;
                /** @description Filter: id greater than or equal to */
                id__gte?: number;
                /** @description Filter: type equal to */
                type?: ("TAKE_SNAPSHOT" | "RUN_DIAGNOSTICS" | "CHECK_COMPLIANCE" | "RUN_DEVICE_SCRIPT" | "DISCOVER_DEVICE_TYPE" | "SCAN_SUBNETS" | "PURGE_DATABASE" | "TAKE_GROUP_SNAPSHOT" | "CHECK_GROUP_COMPLIANCE" | "CHECK_GROUP_SOFTWARE" | "RUN_GROUP_DIAGNOSTICS" | "RUN_DEVICE_GROUP_SCRIPT")[];
                /** @description Filter: type not equal to */
                type__n?: ("TAKE_SNAPSHOT" | "RUN_DIAGNOSTICS" | "CHECK_COMPLIANCE" | "RUN_DEVICE_SCRIPT" | "DISCOVER_DEVICE_TYPE" | "SCAN_SUBNETS" | "PURGE_DATABASE" | "TAKE_GROUP_SNAPSHOT" | "CHECK_GROUP_COMPLIANCE" | "CHECK_GROUP_SOFTWARE" | "RUN_GROUP_DIAGNOSTICS" | "RUN_DEVICE_GROUP_SCRIPT")[];
                /** @description Filter: type is empty (null, or an empty string) for true, isn't for false */
                type__empty?: boolean;
                /** @description Filter: status equal to */
                status?: ("CANCELLED" | "FAILURE" | "NEW" | "RUNNING" | "SCHEDULED" | "SUCCESS" | "WAITING" | "DELAYED")[];
                /** @description Filter: status not equal to */
                status__n?: ("CANCELLED" | "FAILURE" | "NEW" | "RUNNING" | "SCHEDULED" | "SUCCESS" | "WAITING" | "DELAYED")[];
                /** @description Filter: status is empty (null, or an empty string) for true, isn't for false */
                status__empty?: boolean;
                /** @description Filter: creator equal to */
                creator?: string[];
                /** @description Filter: creator not equal to */
                creator__n?: string[];
                /** @description Filter: creator equal to, ignoring the case */
                creator__ie?: string[];
                /** @description Filter: creator not equal to, ignoring the case */
                creator__nie?: string[];
                /** @description Filter: creator contains, ignoring the case */
                creator__ic?: string[];
                /** @description Filter: creator doesn't contain, ignoring the case */
                creator__nic?: string[];
                /** @description Filter: creator starts with, ignoring the case */
                creator__isw?: string[];
                /** @description Filter: creator doesn't start with, ignoring the case */
                creator__nisw?: string[];
                /** @description Filter: creator ends with, ignoring the case */
                creator__iew?: string[];
                /** @description Filter: creator doesn't end with, ignoring the case */
                creator__niew?: string[];
                /** @description Filter: creator matches the (POSIX) regular expression */
                creator__regex?: string[];
                /** @description Filter: creator matches the (POSIX) regular expression, ignoring the case */
                creator__iregex?: string[];
                /** @description Filter: creator is empty (null, or an empty string) for true, isn't for false */
                creator__empty?: boolean;
                /** @description Filter: target equal to */
                target?: string[];
                /** @description Filter: target not equal to */
                target__n?: string[];
                /** @description Filter: target equal to, ignoring the case */
                target__ie?: string[];
                /** @description Filter: target not equal to, ignoring the case */
                target__nie?: string[];
                /** @description Filter: target contains, ignoring the case */
                target__ic?: string[];
                /** @description Filter: target doesn't contain, ignoring the case */
                target__nic?: string[];
                /** @description Filter: target starts with, ignoring the case */
                target__isw?: string[];
                /** @description Filter: target doesn't start with, ignoring the case */
                target__nisw?: string[];
                /** @description Filter: target ends with, ignoring the case */
                target__iew?: string[];
                /** @description Filter: target doesn't end with, ignoring the case */
                target__niew?: string[];
                /** @description Filter: target matches the (POSIX) regular expression */
                target__regex?: string[];
                /** @description Filter: target matches the (POSIX) regular expression, ignoring the case */
                target__iregex?: string[];
                /** @description Filter: target is empty (null, or an empty string) for true, isn't for false */
                target__empty?: boolean;
                /** @description Filter: comments equal to */
                comments?: string[];
                /** @description Filter: comments not equal to */
                comments__n?: string[];
                /** @description Filter: comments equal to, ignoring the case */
                comments__ie?: string[];
                /** @description Filter: comments not equal to, ignoring the case */
                comments__nie?: string[];
                /** @description Filter: comments contains, ignoring the case */
                comments__ic?: string[];
                /** @description Filter: comments doesn't contain, ignoring the case */
                comments__nic?: string[];
                /** @description Filter: comments starts with, ignoring the case */
                comments__isw?: string[];
                /** @description Filter: comments doesn't start with, ignoring the case */
                comments__nisw?: string[];
                /** @description Filter: comments ends with, ignoring the case */
                comments__iew?: string[];
                /** @description Filter: comments doesn't end with, ignoring the case */
                comments__niew?: string[];
                /** @description Filter: comments matches the (POSIX) regular expression */
                comments__regex?: string[];
                /** @description Filter: comments matches the (POSIX) regular expression, ignoring the case */
                comments__iregex?: string[];
                /** @description Filter: comments is empty (null, or an empty string) for true, isn't for false */
                comments__empty?: boolean;
                /** @description Filter: priority equal to */
                priority?: number[];
                /** @description Filter: priority not equal to */
                priority__n?: number[];
                /** @description Filter: priority lower than */
                priority__lt?: number;
                /** @description Filter: priority lower than or equal to */
                priority__lte?: number;
                /** @description Filter: priority greater than */
                priority__gt?: number;
                /** @description Filter: priority greater than or equal to */
                priority__gte?: number;
                /** @description Filter: priority is empty (null, or an empty string) for true, isn't for false */
                priority__empty?: boolean;
                /** @description Filter: scheduleType equal to */
                scheduleType?: ("ASAP" | "AT" | "DAILY" | "MONTHLY" | "WEEKLY" | "HOURLY")[];
                /** @description Filter: scheduleType not equal to */
                scheduleType__n?: ("ASAP" | "AT" | "DAILY" | "MONTHLY" | "WEEKLY" | "HOURLY")[];
                /** @description Filter: scheduleType is empty (null, or an empty string) for true, isn't for false */
                scheduleType__empty?: boolean;
                /** @description Filter: scheduleReference equal to */
                scheduleReference?: string[];
                /** @description Filter: scheduleReference not equal to */
                scheduleReference__n?: string[];
                /** @description Filter: scheduleReference lower than */
                scheduleReference__lt?: string;
                /** @description Filter: scheduleReference lower than or equal to */
                scheduleReference__lte?: string;
                /** @description Filter: scheduleReference greater than */
                scheduleReference__gt?: string;
                /** @description Filter: scheduleReference greater than or equal to */
                scheduleReference__gte?: string;
                /** @description Filter: scheduleReference is empty (null, or an empty string) for true, isn't for false */
                scheduleReference__empty?: boolean;
                /** @description Filter: creationDate equal to */
                creationDate?: string[];
                /** @description Filter: creationDate not equal to */
                creationDate__n?: string[];
                /** @description Filter: creationDate lower than */
                creationDate__lt?: string;
                /** @description Filter: creationDate lower than or equal to */
                creationDate__lte?: string;
                /** @description Filter: creationDate greater than */
                creationDate__gt?: string;
                /** @description Filter: creationDate greater than or equal to */
                creationDate__gte?: string;
                /** @description Filter: creationDate is empty (null, or an empty string) for true, isn't for false */
                creationDate__empty?: boolean;
                /** @description Filter: changeDate equal to */
                changeDate?: string[];
                /** @description Filter: changeDate not equal to */
                changeDate__n?: string[];
                /** @description Filter: changeDate lower than */
                changeDate__lt?: string;
                /** @description Filter: changeDate lower than or equal to */
                changeDate__lte?: string;
                /** @description Filter: changeDate greater than */
                changeDate__gt?: string;
                /** @description Filter: changeDate greater than or equal to */
                changeDate__gte?: string;
                /** @description Filter: changeDate is empty (null, or an empty string) for true, isn't for false */
                changeDate__empty?: boolean;
                /** @description Filter: executionDate equal to */
                executionDate?: string[];
                /** @description Filter: executionDate not equal to */
                executionDate__n?: string[];
                /** @description Filter: executionDate lower than */
                executionDate__lt?: string;
                /** @description Filter: executionDate lower than or equal to */
                executionDate__lte?: string;
                /** @description Filter: executionDate greater than */
                executionDate__gt?: string;
                /** @description Filter: executionDate greater than or equal to */
                executionDate__gte?: string;
                /** @description Filter: executionDate is empty (null, or an empty string) for true, isn't for false */
                executionDate__empty?: boolean;
                /** @description Filter: date equal to */
                date?: string[];
                /** @description Filter: date not equal to */
                date__n?: string[];
                /** @description Filter: date lower than */
                date__lt?: string;
                /** @description Filter: date lower than or equal to */
                date__lte?: string;
                /** @description Filter: date greater than */
                date__gt?: string;
                /** @description Filter: date greater than or equal to */
                date__gte?: string;
                /** @description Filter: date is empty (null, or an empty string) for true, isn't for false */
                date__empty?: boolean;
                /** @description Filter: activity equal to */
                activity?: number[];
                /** @description Filter: activity not equal to */
                activity__n?: number[];
                /** @description Filter: activity lower than */
                activity__lt?: number;
                /** @description Filter: activity lower than or equal to */
                activity__lte?: number;
                /** @description Filter: activity greater than */
                activity__gt?: number;
                /** @description Filter: activity greater than or equal to */
                activity__gte?: number;
                /** @description Filter: activity is empty (null, or an empty string) for true, isn't for false */
                activity__empty?: boolean;
                /** @description Filter: device equal to */
                device?: number[];
                /** @description Filter: device not equal to */
                device__n?: number[];
                /** @description Filter: device is empty (null, or an empty string) for true, isn't for false */
                device__empty?: boolean;
                /** @description Filter: group equal to */
                group?: number[];
                /** @description Filter: group not equal to */
                group__n?: number[];
                /** @description Filter: group is empty (null, or an empty string) for true, isn't for false */
                group__empty?: boolean;
                /** @description Filter: parentTask equal to */
                parentTask?: number[];
                /** @description Filter: parentTask not equal to */
                parentTask__n?: number[];
                /** @description Filter: parentTask is empty (null, or an empty string) for true, isn't for false */
                parentTask__empty?: boolean;
                /** @description Filter: childOrder equal to */
                childOrder?: number[];
                /** @description Filter: childOrder not equal to */
                childOrder__n?: number[];
                /** @description Filter: childOrder lower than */
                childOrder__lt?: number;
                /** @description Filter: childOrder lower than or equal to */
                childOrder__lte?: number;
                /** @description Filter: childOrder greater than */
                childOrder__gt?: number;
                /** @description Filter: childOrder greater than or equal to */
                childOrder__gte?: number;
                /** @description Filter: childOrder is empty (null, or an empty string) for true, isn't for false */
                childOrder__empty?: boolean;
                /** @description Filter: runnerId equal to */
                runnerId?: string[];
                /** @description Filter: runnerId not equal to */
                runnerId__n?: string[];
                /** @description Filter: runnerId equal to, ignoring the case */
                runnerId__ie?: string[];
                /** @description Filter: runnerId not equal to, ignoring the case */
                runnerId__nie?: string[];
                /** @description Filter: runnerId contains, ignoring the case */
                runnerId__ic?: string[];
                /** @description Filter: runnerId doesn't contain, ignoring the case */
                runnerId__nic?: string[];
                /** @description Filter: runnerId starts with, ignoring the case */
                runnerId__isw?: string[];
                /** @description Filter: runnerId doesn't start with, ignoring the case */
                runnerId__nisw?: string[];
                /** @description Filter: runnerId ends with, ignoring the case */
                runnerId__iew?: string[];
                /** @description Filter: runnerId doesn't end with, ignoring the case */
                runnerId__niew?: string[];
                /** @description Filter: runnerId matches the (POSIX) regular expression */
                runnerId__regex?: string[];
                /** @description Filter: runnerId matches the (POSIX) regular expression, ignoring the case */
                runnerId__iregex?: string[];
                /** @description Filter: runnerId is empty (null, or an empty string) for true, isn't for false */
                runnerId__empty?: boolean;
                /** @description Filter: debugEnabled equal to */
                debugEnabled?: boolean[];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Stats"];
                    "application/xml": components["schemas"]["Stats"];
                    "application/yaml": components["schemas"]["Stats"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
        };
    };
    listUsers: {
        parameters: {
            query?: {
                /** @description Position to continue the list from: the cursor of the next link of the previous page (opaque); only the limit and the selection parameters can change from a page to the next one */
                cursor?: components["parameters"]["Cursor"];
                /** @description Number of items of the page (0: all the items); by default, the page size of the server (100 unless configured otherwise) */
                limit?: components["parameters"]["Limit"];
                /** @description Sort fields, comma-separated, - for a descending order */
                sort?: ("id" | "-id" | "username" | "-username" | "local" | "-local" | "level" | "-level")[];
                /** @description Free text search; fields: username */
                q?: string;
                /** @description true to count the matching items (in count; not counted by default) */
                count?: components["parameters"]["Count"];
                /** @description View of the items: brief (the declared schema), or full (all the properties of the object) */
                view?: components["parameters"]["ListView"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description Filter: id equal to */
                id?: number[];
                /** @description Filter: id not equal to */
                id__n?: number[];
                /** @description Filter: id lower than */
                id__lt?: number;
                /** @description Filter: id lower than or equal to */
                id__lte?: number;
                /** @description Filter: id greater than */
                id__gt?: number;
                /** @description Filter: id greater than or equal to */
                id__gte?: number;
                /** @description Filter: username equal to */
                username?: string[];
                /** @description Filter: username not equal to */
                username__n?: string[];
                /** @description Filter: username equal to, ignoring the case */
                username__ie?: string[];
                /** @description Filter: username not equal to, ignoring the case */
                username__nie?: string[];
                /** @description Filter: username contains, ignoring the case */
                username__ic?: string[];
                /** @description Filter: username doesn't contain, ignoring the case */
                username__nic?: string[];
                /** @description Filter: username starts with, ignoring the case */
                username__isw?: string[];
                /** @description Filter: username doesn't start with, ignoring the case */
                username__nisw?: string[];
                /** @description Filter: username ends with, ignoring the case */
                username__iew?: string[];
                /** @description Filter: username doesn't end with, ignoring the case */
                username__niew?: string[];
                /** @description Filter: username matches the (POSIX) regular expression */
                username__regex?: string[];
                /** @description Filter: username matches the (POSIX) regular expression, ignoring the case */
                username__iregex?: string[];
                /** @description Filter: username is empty (null, or an empty string) for true, isn't for false */
                username__empty?: boolean;
                /** @description Filter: local equal to */
                local?: boolean[];
                /** @description Filter: level equal to */
                level?: number[];
                /** @description Filter: level not equal to */
                level__n?: number[];
                /** @description Filter: level lower than */
                level__lt?: number;
                /** @description Filter: level lower than or equal to */
                level__lte?: number;
                /** @description Filter: level greater than */
                level__gt?: number;
                /** @description Filter: level greater than or equal to */
                level__gte?: number;
                /** @description Filter: level is empty (null, or an empty string) for true, isn't for false */
                level__empty?: boolean;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    Link: components["headers"]["Link"];
                    "X-Total-Count": components["headers"]["X-Total-Count"];
                    "Content-Disposition": components["headers"]["Content-Disposition"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ListResponseUser"];
                    "application/xml": components["schemas"]["ListResponseUser"];
                    "application/yaml": components["schemas"]["ListResponseUser"];
                    "text/csv": string;
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": string;
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
        };
    };
    createUser: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["UserRequest"];
                "application/xml": components["schemas"]["UserRequest"];
                "application/yaml": components["schemas"]["UserRequest"];
            };
        };
        responses: {
            /** @description Created (Location: the new object) */
            201: {
                headers: {
                    Location: components["headers"]["Location"];
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["User"];
                    "application/xml": components["schemas"]["User"];
                    "application/yaml": components["schemas"]["User"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            409: components["responses"]["Conflict"];
        };
    };
    getUser: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
            };
            header?: never;
            path: {
                /** @description User ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["User"];
                    "application/xml": components["schemas"]["User"];
                    "application/yaml": components["schemas"]["User"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
        };
    };
    replaceUser: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
            };
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description User ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["UserRequest"];
                "application/xml": components["schemas"]["UserRequest"];
                "application/yaml": components["schemas"]["UserRequest"];
            };
        };
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["User"];
                    "application/xml": components["schemas"]["User"];
                    "application/yaml": components["schemas"]["User"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    deleteUser: {
        parameters: {
            query?: never;
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description User ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description No content */
            204: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    updateUser: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
            };
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description User ID */
                id: number;
            };
            cookie?: never;
        };
        /** @description The properties to change */
        requestBody: {
            content: {
                "application/merge-patch+json": components["schemas"]["UserPatch"];
                "application/json": components["schemas"]["UserPatch"];
                "application/xml": components["schemas"]["UserPatch"];
                "application/yaml": components["schemas"]["UserPatch"];
            };
        };
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["User"];
                    "application/xml": components["schemas"]["User"];
                    "application/yaml": components["schemas"]["User"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    listVaultInstances: {
        parameters: {
            query?: {
                /** @description Position to continue the list from: the cursor of the next link of the previous page (opaque); only the limit and the selection parameters can change from a page to the next one */
                cursor?: components["parameters"]["Cursor"];
                /** @description Number of items of the page (0: all the items); by default, the page size of the server (100 unless configured otherwise) */
                limit?: components["parameters"]["Limit"];
                /** @description Sort fields, comma-separated, - for a descending order */
                sort?: ("id" | "-id" | "name" | "-name" | "type" | "-type" | "baseUrl" | "-baseUrl" | "authMethod" | "-authMethod" | "changeDate" | "-changeDate")[];
                /** @description Free text search; fields: name, baseUrl, namespace */
                q?: string;
                /** @description true to count the matching items (in count; not counted by default) */
                count?: components["parameters"]["Count"];
                /** @description View of the items: brief (the declared schema), or full (all the properties of the object) */
                view?: components["parameters"]["ListView"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
                /** @description Filter: id equal to */
                id?: number[];
                /** @description Filter: id not equal to */
                id__n?: number[];
                /** @description Filter: id lower than */
                id__lt?: number;
                /** @description Filter: id lower than or equal to */
                id__lte?: number;
                /** @description Filter: id greater than */
                id__gt?: number;
                /** @description Filter: id greater than or equal to */
                id__gte?: number;
                /** @description Filter: name equal to */
                name?: string[];
                /** @description Filter: name not equal to */
                name__n?: string[];
                /** @description Filter: name equal to, ignoring the case */
                name__ie?: string[];
                /** @description Filter: name not equal to, ignoring the case */
                name__nie?: string[];
                /** @description Filter: name contains, ignoring the case */
                name__ic?: string[];
                /** @description Filter: name doesn't contain, ignoring the case */
                name__nic?: string[];
                /** @description Filter: name starts with, ignoring the case */
                name__isw?: string[];
                /** @description Filter: name doesn't start with, ignoring the case */
                name__nisw?: string[];
                /** @description Filter: name ends with, ignoring the case */
                name__iew?: string[];
                /** @description Filter: name doesn't end with, ignoring the case */
                name__niew?: string[];
                /** @description Filter: name matches the (POSIX) regular expression */
                name__regex?: string[];
                /** @description Filter: name matches the (POSIX) regular expression, ignoring the case */
                name__iregex?: string[];
                /** @description Filter: name is empty (null, or an empty string) for true, isn't for false */
                name__empty?: boolean;
                /** @description Filter: type equal to */
                type?: "HASHICORP_KV2"[];
                /** @description Filter: type not equal to */
                type__n?: "HASHICORP_KV2"[];
                /** @description Filter: type is empty (null, or an empty string) for true, isn't for false */
                type__empty?: boolean;
                /** @description Filter: baseUrl equal to */
                baseUrl?: string[];
                /** @description Filter: baseUrl not equal to */
                baseUrl__n?: string[];
                /** @description Filter: baseUrl equal to, ignoring the case */
                baseUrl__ie?: string[];
                /** @description Filter: baseUrl not equal to, ignoring the case */
                baseUrl__nie?: string[];
                /** @description Filter: baseUrl contains, ignoring the case */
                baseUrl__ic?: string[];
                /** @description Filter: baseUrl doesn't contain, ignoring the case */
                baseUrl__nic?: string[];
                /** @description Filter: baseUrl starts with, ignoring the case */
                baseUrl__isw?: string[];
                /** @description Filter: baseUrl doesn't start with, ignoring the case */
                baseUrl__nisw?: string[];
                /** @description Filter: baseUrl ends with, ignoring the case */
                baseUrl__iew?: string[];
                /** @description Filter: baseUrl doesn't end with, ignoring the case */
                baseUrl__niew?: string[];
                /** @description Filter: baseUrl matches the (POSIX) regular expression */
                baseUrl__regex?: string[];
                /** @description Filter: baseUrl matches the (POSIX) regular expression, ignoring the case */
                baseUrl__iregex?: string[];
                /** @description Filter: baseUrl is empty (null, or an empty string) for true, isn't for false */
                baseUrl__empty?: boolean;
                /** @description Filter: namespace equal to */
                namespace?: string[];
                /** @description Filter: namespace not equal to */
                namespace__n?: string[];
                /** @description Filter: namespace equal to, ignoring the case */
                namespace__ie?: string[];
                /** @description Filter: namespace not equal to, ignoring the case */
                namespace__nie?: string[];
                /** @description Filter: namespace contains, ignoring the case */
                namespace__ic?: string[];
                /** @description Filter: namespace doesn't contain, ignoring the case */
                namespace__nic?: string[];
                /** @description Filter: namespace starts with, ignoring the case */
                namespace__isw?: string[];
                /** @description Filter: namespace doesn't start with, ignoring the case */
                namespace__nisw?: string[];
                /** @description Filter: namespace ends with, ignoring the case */
                namespace__iew?: string[];
                /** @description Filter: namespace doesn't end with, ignoring the case */
                namespace__niew?: string[];
                /** @description Filter: namespace matches the (POSIX) regular expression */
                namespace__regex?: string[];
                /** @description Filter: namespace matches the (POSIX) regular expression, ignoring the case */
                namespace__iregex?: string[];
                /** @description Filter: namespace is empty (null, or an empty string) for true, isn't for false */
                namespace__empty?: boolean;
                /** @description Filter: authMethod equal to */
                authMethod?: ("APPROLE" | "JWT")[];
                /** @description Filter: authMethod not equal to */
                authMethod__n?: ("APPROLE" | "JWT")[];
                /** @description Filter: authMethod is empty (null, or an empty string) for true, isn't for false */
                authMethod__empty?: boolean;
                /** @description Filter: changeDate equal to */
                changeDate?: string[];
                /** @description Filter: changeDate not equal to */
                changeDate__n?: string[];
                /** @description Filter: changeDate lower than */
                changeDate__lt?: string;
                /** @description Filter: changeDate lower than or equal to */
                changeDate__lte?: string;
                /** @description Filter: changeDate greater than */
                changeDate__gt?: string;
                /** @description Filter: changeDate greater than or equal to */
                changeDate__gte?: string;
                /** @description Filter: changeDate is empty (null, or an empty string) for true, isn't for false */
                changeDate__empty?: boolean;
                /** @description Filter: nonAdminUse equal to */
                nonAdminUse?: boolean[];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    Link: components["headers"]["Link"];
                    "X-Total-Count": components["headers"]["X-Total-Count"];
                    "Content-Disposition": components["headers"]["Content-Disposition"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ListResponseVaultInstance"];
                    "application/xml": components["schemas"]["ListResponseVaultInstance"];
                    "application/yaml": components["schemas"]["ListResponseVaultInstance"];
                    "text/csv": string;
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet": string;
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
        };
    };
    createVaultInstance: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["VaultInstanceRequest"];
                "application/xml": components["schemas"]["VaultInstanceRequest"];
                "application/yaml": components["schemas"]["VaultInstanceRequest"];
            };
        };
        responses: {
            /** @description Created (Location: the new object) */
            201: {
                headers: {
                    Location: components["headers"]["Location"];
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["VaultInstance"];
                    "application/xml": components["schemas"]["VaultInstance"];
                    "application/yaml": components["schemas"]["VaultInstance"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            409: components["responses"]["Conflict"];
        };
    };
    getVaultInstance: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
            };
            header?: never;
            path: {
                /** @description Vault instance ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["VaultInstance"];
                    "application/xml": components["schemas"]["VaultInstance"];
                    "application/yaml": components["schemas"]["VaultInstance"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            404: components["responses"]["NotFound"];
        };
    };
    replaceVaultInstance: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
            };
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description Vault instance ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["VaultInstanceRequest"];
                "application/xml": components["schemas"]["VaultInstanceRequest"];
                "application/yaml": components["schemas"]["VaultInstanceRequest"];
            };
        };
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["VaultInstance"];
                    "application/xml": components["schemas"]["VaultInstance"];
                    "application/yaml": components["schemas"]["VaultInstance"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    deleteVaultInstance: {
        parameters: {
            query?: never;
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description Vault instance ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description No content */
            204: {
                headers: {
                    [name: string]: unknown;
                };
                content?: never;
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    updateVaultInstance: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
            };
            header?: {
                /** @description The revision (ETag, "3") the object must still be at, or the change is refused (412) */
                "If-Match"?: components["parameters"]["IfMatch"];
            };
            path: {
                /** @description Vault instance ID */
                id: number;
            };
            cookie?: never;
        };
        /** @description The properties to change */
        requestBody: {
            content: {
                "application/merge-patch+json": components["schemas"]["VaultInstancePatch"];
                "application/json": components["schemas"]["VaultInstancePatch"];
                "application/xml": components["schemas"]["VaultInstancePatch"];
                "application/yaml": components["schemas"]["VaultInstancePatch"];
            };
        };
        responses: {
            /** @description OK */
            200: {
                headers: {
                    ETag: components["headers"]["ETag"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["VaultInstance"];
                    "application/xml": components["schemas"]["VaultInstance"];
                    "application/yaml": components["schemas"]["VaultInstance"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
            412: components["responses"]["PreconditionFailed"];
        };
    };
    testVaultInstance: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
            };
            header?: never;
            path: {
                /** @description Vault instance ID */
                id: number;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description OK */
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["VaultConnectionTest"];
                    "application/xml": components["schemas"]["VaultConnectionTest"];
                    "application/yaml": components["schemas"]["VaultConnectionTest"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            404: components["responses"]["NotFound"];
            409: components["responses"]["Conflict"];
        };
    };
    testVaultInstanceDefinition: {
        parameters: {
            query?: {
                /** @description View of the object: full (the declared schema), or brief (the identifying properties only) */
                view?: components["parameters"]["View"];
                /** @description Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer */
                fields?: components["parameters"]["Fields"];
                /** @description Properties not to write, even required, comma-separated */
                omit?: components["parameters"]["Omit"];
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["VaultInstanceRequest"];
                "application/xml": components["schemas"]["VaultInstanceRequest"];
                "application/yaml": components["schemas"]["VaultInstanceRequest"];
            };
        };
        responses: {
            /** @description OK */
            200: {
                headers: {
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["VaultConnectionTest"];
                    "application/xml": components["schemas"]["VaultConnectionTest"];
                    "application/yaml": components["schemas"]["VaultConnectionTest"];
                };
            };
            400: components["responses"]["BadRequest"];
            401: components["responses"]["Unauthorized"];
            403: components["responses"]["Forbidden"];
            409: components["responses"]["Conflict"];
        };
    };
}

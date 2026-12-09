@ignore
Feature: Registro de usuario reutilizable como precondición

  Scenario: Registrar el usuario recibido como argumento
    Given url urlBase
    And path 'signup'
    And request read('classpath:plantillas/solicitud_autenticacion.json')
    When method post
    Then status 200
    And assert typeof response != 'object' || !response.errorMessage

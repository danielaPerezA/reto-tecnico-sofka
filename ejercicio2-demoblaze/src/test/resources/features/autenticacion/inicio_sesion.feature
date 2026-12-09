@inicio_sesion
Feature: Servicio de inicio de sesión (login) de Demoblaze

  Background:
    * url urlBase
    * def usuarioPrueba = DataUsuarios.usuarioNuevo()
    * def usuario = usuarioPrueba.usuario
    * def claveCodificada = DataUsuarios.codificarClave(usuarioPrueba.clave)
    * call read('classpath:features/comunes/registrar_usuario.feature') { usuario: '#(usuario)', claveCodificada: '#(claveCodificada)' }

  @inicio_sesion_exitoso
  Scenario: Usuario y password correctos
    Given path 'login'
    And request read('classpath:plantillas/solicitud_autenticacion.json')
    When method post
    Then status 200
    And match response == mensajes.patronToken
    And print 'Salida - login con credenciales correctas:', response

  @inicio_sesion_clave_incorrecta
  Scenario: Usuario correcto y password incorrecto
    * def claveCodificada = DataUsuarios.codificarClave(DataUsuarios.claveAleatoria())
    Given path 'login'
    And request read('classpath:plantillas/solicitud_autenticacion.json')
    When method post
    Then status 200
    And match response.errorMessage == mensajes.claveIncorrecta
    And print 'Salida - login con password incorrecto:', response

  @inicio_sesion_usuario_inexistente
  Scenario: Usuario inexistente
    * def usuario = DataUsuarios.usuarioNuevo().usuario
    Given path 'login'
    And request read('classpath:plantillas/solicitud_autenticacion.json')
    When method post
    Then status 200
    And match response.errorMessage == mensajes.usuarioInexistente
    And print 'Salida - login con usuario inexistente:', response

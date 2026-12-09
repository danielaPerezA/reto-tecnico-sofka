@registro
Feature: Servicio de registro de usuarios (signup) de Demoblaze

  Background:
    * url urlBase
    * def usuarioPrueba = DataUsuarios.usuarioNuevo()
    * def usuario = usuarioPrueba.usuario
    * def claveCodificada = DataUsuarios.codificarClave(usuarioPrueba.clave)

  @registro_exitoso
  Scenario: Crear un nuevo usuario
    Given path 'signup'
    And request read('classpath:plantillas/solicitud_autenticacion.json')
    When method post
    Then status 200
    And assert typeof response != 'object' || !response.errorMessage
    And print 'Salida - registro de usuario nuevo:', response

  @registro_usuario_existente
  Scenario: Intentar crear un usuario ya existente
    * call read('classpath:features/comunes/registrar_usuario.feature') { usuario: '#(usuario)', claveCodificada: '#(claveCodificada)' }
    Given path 'signup'
    And request read('classpath:plantillas/solicitud_autenticacion.json')
    When method post
    Then status 200
    And match response.errorMessage == mensajes.usuarioExistente
    And print 'Salida - registro de usuario existente:', response

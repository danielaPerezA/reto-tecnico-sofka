function fn() {
  var LectorConfiguracion = Java.type('com.reto.demoblaze.utils.LectorConfiguracion');
  var ConstantesVariablesEntorno = Java.type('com.reto.demoblaze.utils.constantes.ConstantesVariablesEntorno');

  karate.configure('connectTimeout', 15000);
  karate.configure('readTimeout', 15000);
  karate.configure('logPrettyRequest', true);
  karate.configure('logPrettyResponse', true);

  return {
    urlBase: LectorConfiguracion.obtenerVariable(ConstantesVariablesEntorno.URL_API),
    DataUsuarios: Java.type('com.reto.demoblaze.data.DataUsuarios'),
    mensajes: read('classpath:esperados/mensajes_esperados.json')
  };
}

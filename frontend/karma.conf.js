module.exports = (config) => config.set({
  frameworks: ['jasmine'],
  plugins: [require('karma-jasmine'), require('karma-chrome-launcher'), require('karma-jasmine-html-reporter')],
  reporters: ['progress', 'kjhtml'],
  browsers: ['Chrome'],
  customLaunchers: { ChromeCI: { base: 'ChromeHeadless', flags: ['--no-sandbox'] } },
});
